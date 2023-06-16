package com.github.aakumykov.yandex_disk_monitor.view_models;

import android.util.Log;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_client.YandexDiskCloudClient;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.SoundDownloader;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.LimitsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.ListSortingConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.PreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepositoryDuplicateException;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.ListingRepository;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.IdleListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.yandex_disk_client.YandexDiskClient;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.List;

import javax.inject.Provider;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class ItemsGridViewModel extends ViewModel {

    private static final String TAG = ItemsGridViewModel.class.getSimpleName();

    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final YandexDiskCloudClient<CloudItem, SortingMode> mYandexDiskClient;
    private ListingRepository mListingRepository;
    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
//    private final SoundCheckerStarter mSoundCheckerStarter;
    private final Provider<SoundDownloader> mSoundDownloaderProvider;

    private LiveData<List<SoundFileInfo>> mSoundNeedingListLiveData;
    private LiveData<List<PreviewInfo>> mPreviewNeedingListLiveData;
    private LiveData<List<DownloadLinkInfo>> mDownloadLinkNeedingListLiveData;

    private final SingleLiveEvent<ListState> mListStateSingleLiveEvent = new SingleLiveEvent<>();

    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private boolean mIsRefreshingNow = false;
    private boolean mIsLoadingNow = false;
    private int mRefreshingStartOffset = 0;


    public ItemsGridViewModel(AppPreferences appPreferences,
                              CloudItemRepository cloudItemRepository,
                              YandexDiskClient yandexDiskClient,
                              ListingRepository listingRepository,
                              PreviewDownloadStarter previewDownloadStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                              Provider<SoundDownloader> soundDownloaderProvider
    ) {
        mAppPreferences = appPreferences;
        mCloudItemRepository = cloudItemRepository;
        mYandexDiskClient = yandexDiskClient;
        mListingRepository = listingRepository;
        mPreviewDownloadStarter = previewDownloadStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mSoundDownloaderProvider = soundDownloaderProvider;

        subscribeToListChanges();
    }


    public LiveData<List<CloudItem>> getList() {
        // FIXME: сделать динамическим
        return mCloudItemRepository.getAllItems(ListSortingConfig.DEFAULT_SORTING_MODE);
    }

    public LiveData<ListState> getListState() {
        return mListStateSingleLiveEvent;
    }

    public void refreshList() {
//        refreshListOld();
        mRefreshingStartOffset = 0;
        refreshListNew(mRefreshingStartOffset);
    }

    private void refreshListNew(final int startOffset) {

        if (mIsRefreshingNow)
            return;

        final String resourceKey = mAppPreferences.getResourceKey();
        if (null == resourceKey) {
            Log.e(TAG, "loadMoreItems: resourceKey is null");
            return; }


        final Single<List<CloudItem>> refreshingSingle = mYandexDiskClient
                .getListAsync(resourceKey,
                        null,
                        ListSortingConfig.DEFAULT_SORTING_MODE,
                        startOffset,
                        LimitsConfig.CHECK_FOR_UPDATES_LOADING_PORTION_SIZE);

        Disposable refreshingDisposable = refreshingSingle
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(disposable -> mIsRefreshingNow = true)
                .doOnTerminate(() -> mIsRefreshingNow = false)
                .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                    @Override
                    public void onSuccess(List<CloudItem> list) {
                        setIdleListState();
                        saveAndLoadMore(list);
                    }

                    @Override
                    public void onError(Throwable e) {
                        setErrorListState(e);
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });

        mCompositeDisposable.add(refreshingDisposable);
    }

    private void saveAndLoadMore(List<CloudItem> list) {
        try {
            for (CloudItem cloudItem : list)
                mCloudItemRepository.addItem(cloudItem);

            mRefreshingStartOffset += list.size();
            refreshListNew(mRefreshingStartOffset);
        }
        catch (CloudItemRepositoryDuplicateException e) {
            Log.d(TAG, "saveAndLoadMore: дошли до начала существующего списка, " +
                    "получение новых элементов завершено.");
        }
    }

    private void setIdleListState() {
        mListStateSingleLiveEvent.setValue(new IdleListState());
    }

    private void setBusyListState(@StringRes int messageStringRes) {
        mListStateSingleLiveEvent.setValue(new BusyListState(messageStringRes));
    }

    private void setErrorListState(Throwable t) {
        mListStateSingleLiveEvent.setValue(new ErrorListState(t));
    }

    private void refreshListOld() {
        if (mIsRefreshingNow)
            return;

        final Single<List<CloudItem>> checkingSingle;
        if (mAppPreferences.getIsSortFromNewToOld())
            checkingSingle = mListingRepository.checkForNewItemsWithSortingFromNewToOld();
        else
            checkingSingle = mListingRepository.checkForNewItemsWithSortingFromOldToNew();


        mCompositeDisposable.add(
                checkingSingle
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())

                        .doOnSubscribe(s -> {
                            mIsRefreshingNow = true;
                            mListStateSingleLiveEvent.setValue(new BusyListState(R.string.checking_for_new_items));
                        })
                        .doOnTerminate(() -> {
                            mIsRefreshingNow = false;
                            mListStateSingleLiveEvent.setValue(new IdleListState());
                        })

                        .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                            @Override
                            public void onSuccess(List<CloudItem> cloudItemList) {
//                                increaseAllItemsDisplayWindow(cloudItemList.size());
//                                sendToast(new PluralTextMessage(R.plurals.new_elements, cloudItemList.size()));
                            }

                            @Override
                            public void onError(Throwable e) {
                                setErrorListState(e);
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );
    }


    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromListChanges();
        mCompositeDisposable.dispose();
    }


    private void subscribeToListChanges() {
        mSoundNeedingListLiveData = mCloudItemRepository.getSoundInfoNeedingItem();
        mSoundNeedingListLiveData.observeForever(this::onSoundNeedingListChanged);

        mDownloadLinkNeedingListLiveData = mCloudItemRepository.getDownloadLinkNeedingItems();
        mDownloadLinkNeedingListLiveData.observeForever(this::onDownloadLinkNeedingListChanged);

        mPreviewNeedingListLiveData = mCloudItemRepository.getPreviewNeedingItems();
        mPreviewNeedingListLiveData.observeForever(this::onPreviewNeedingListChanged);
    }

    private void unsubscribeFromListChanges() {
        mPreviewNeedingListLiveData.removeObserver(this::onPreviewNeedingListChanged);
        mDownloadLinkNeedingListLiveData.removeObserver(this::onDownloadLinkNeedingListChanged);
        mSoundNeedingListLiveData.removeObserver(this::onSoundNeedingListChanged);
    }


    private void onPreviewNeedingListChanged(List<PreviewInfo> list) {
        for (PreviewInfo previewInfo : list)
            mPreviewDownloadStarter.loadPreviewFor(previewInfo);
    }

    private void onDownloadLinkNeedingListChanged(List<DownloadLinkInfo> list) {
        for (DownloadLinkInfo downloadLinkInfo : list)
            mDownloadLinkLoadingStarter.getDownloadLinkFor(downloadLinkInfo);
    }

    private void onSoundNeedingListChanged(List<SoundFileInfo> soundFileInfoList) {
        for (SoundFileInfo soundFileInfo : soundFileInfoList) {
            mSoundDownloaderProvider.get().checkAndDownloadSoundFor(soundFileInfo.id);
        }
    }

    public void loadMoreItems() {

        if (mIsLoadingNow)
            return;

        final String resourceKey = mAppPreferences.getResourceKey();

        if (null == resourceKey) {
            Log.e(TAG, "loadMoreItems: resourceKey is null");
            return; }

        final int currentListSize = mCloudItemRepository.getExistingItemsCount();
        final SortingMode sortingMode = ListSortingConfig.DEFAULT_SORTING_MODE; // FIXME: сделать динамическим


        final Single<List<CloudItem>> loadingSingle = mYandexDiskClient.getListAsync(resourceKey,
                null,
                sortingMode,
                currentListSize,
                LimitsConfig.LOAD_MORE_PORTION_SIZE
        )
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe(new Consumer<Disposable>() {
                    @Override
                    public void accept(Disposable disposable) throws Exception {
                        mIsLoadingNow = true;
                        setBusyListState(R.string.loading_more_items);
                    }
                })
                .doOnTerminate(new Action() {
                    @Override
                    public void run() throws Exception {
                        mIsLoadingNow = false;
                        setIdleListState();
                    }
                });

        mCompositeDisposable.add(loadingSingle.subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
            @Override
            public void onSuccess(List<CloudItem> list) {
                setIdleListState();
                mCloudItemRepository.addList(list);
            }

            @Override
            public void onError(Throwable e) {
                setErrorListState(e);
                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            }
        }));
    }
}
