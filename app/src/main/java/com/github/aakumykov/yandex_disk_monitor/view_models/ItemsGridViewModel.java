package com.github.aakumykov.yandex_disk_monitor.view_models;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.SoundDownloader;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.ListSortingConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.PreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.ListingRepository;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.IdleListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.List;

import javax.inject.Provider;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class ItemsGridViewModel extends ViewModel {

    private static final String TAG = ItemsGridViewModel.class.getSimpleName();

    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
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


    public ItemsGridViewModel(AppPreferences appPreferences,
                              CloudItemRepository cloudItemRepository,
                              ListingRepository listingRepository,
                              PreviewDownloadStarter previewDownloadStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                              Provider<SoundDownloader> soundDownloaderProvider
    ) {
        mAppPreferences = appPreferences;
        mCloudItemRepository = cloudItemRepository;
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

        if (mIsRefreshingNow)
            return;

        // FIXME:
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
                                mListStateSingleLiveEvent.setValue(new ErrorListState(e));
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

}
