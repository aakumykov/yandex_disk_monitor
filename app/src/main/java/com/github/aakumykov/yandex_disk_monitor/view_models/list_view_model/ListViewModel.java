package com.github.aakumykov.yandex_disk_monitor.view_models.list_view_model;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.arch.core.util.Function;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.LimitsConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemDownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemImageInfo;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemPreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemSoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.other.ListingParams;
import com.github.aakumykov.yandex_disk_monitor.other.PluralTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.ListingRepository;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.IdleListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class ListViewModel extends ViewModel {

    private static final String TAG = ListViewModel.class.getSimpleName();

    private final CloudItemRepository mCloudItemRepository;
    private final ListingRepository mListingRepository;

    private final AtomicBoolean mIsBusy = new AtomicBoolean(false);
    private final UpdatesFetcher mUpdatesFetcher;

    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    private final MutableLiveData<ListState> mListStateMutableLiveData = new MutableLiveData<>();
    // TODO: перенести это в Activity...
    private final SingleLiveEvent<TextMessage> mTextMessageSingleLiveEvent = new SingleLiveEvent<>();

    // TODO: убрать
    private final TimeRepository mTimeRepository;
    private final AppPreferences mAppPreferences;

    private SortingMode mSortingMode = SortingMode.TIME_REVERSE; // TODO: нужно ли здесь?

    private final MutableLiveData<SortingMode> mSortingModeMutableLiveData = new MutableLiveData<>();

    private long mNewItemsTabLastVisitTime;

    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final SoundDownloadingStarter mSoundDownloadingStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;
    private final SoundUploadingStarter mSoundUploadingStarter;

    private Navigator mNavigator; // Устанавливать через сеттер после каждого поворота экрана!

    @NonNull
    private ListingParams mCurrentListingParams = new ListingParams(
            SortingMode.TIME_REVERSE,
            LimitsConfig.LISTING_LIMIT
    );

    private final MutableLiveData<ListingParams> mListingParamsMutableLiveData =
            new MutableLiveData<>();


    public ListViewModel(CloudItemRepository cloudItemRepository,
                         ListingRepository listingRepository,
                         UpdatesFetcher updatesFetcher,
                         TimeRepository timeRepository,
                         AppPreferences appPreferences,
                         PreviewDownloadStarter previewDownloadStarter,
                         DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                         ImageDownloadingStarter imageDownloadingStarter,
                         SoundCheckerStarter soundCheckerStarter,
                         SoundDownloadingStarter soundDownloadingStarter,
                         SoundUploadingStarter soundUploadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mListingRepository = listingRepository;
        mUpdatesFetcher = updatesFetcher;
        mTimeRepository = timeRepository;
        mAppPreferences = appPreferences;
        mPreviewDownloadStarter = previewDownloadStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mSoundCheckerStarter = soundCheckerStarter;
        mImageDownloadingStarter = imageDownloadingStarter;
        mSoundDownloadingStarter = soundDownloadingStarter;
        mSoundUploadingStarter = soundUploadingStarter;

        mNewItemsTabLastVisitTime = mAppPreferences.getNewItemsMaxAge();

        mListingParamsMutableLiveData.setValue(mCurrentListingParams);

        subscribeToListChanges();
    }


    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromListChanges();
        mCompositeDisposable.dispose();
    }


    public void setNavigator(@NonNull Navigator navigator) {
        mNavigator = navigator;
    }

    // Издатели всякого разного
    private LiveData<SortingMode> getSortingModeLiveData() {
        return mSortingModeMutableLiveData;
    }

    public LiveData<List<CloudItem>> getAllItemsLiveData() {

        return Transformations.switchMap(
                getListingParamsLiveData(),
                new Function<ListingParams, LiveData<List<CloudItem>>>() {
                    @Override
                    public LiveData<List<CloudItem>> apply(ListingParams listingParams) {

                        final SortingMode sortingMode = listingParams.sortingMode;
                        final int displayWindow = listingParams.displayWindow;

                        return (SortingMode.TIME_REVERSE.equals(sortingMode)) ?
                                        mListingRepository.getAllItemsFromNewToOld(displayWindow) :
                                        mListingRepository.getAllItemsFromOldToNew(displayWindow);
                    }
                });
    }

    private LiveData<ListingParams> getListingParamsLiveData() {
        return mListingParamsMutableLiveData;
    }

    public LiveData<List<CloudItem>> getNewItemsLiveDataForApp() {
        return Transformations.switchMap(getSortingModeLiveData(), new Function<SortingMode, LiveData<List<CloudItem>>>() {
            @Override
            public LiveData<List<CloudItem>> apply(SortingMode sortingMode) {
                final long maxAge = new Date().getTime() - mAppPreferences.getNewItemsMaxAge();
                return mCloudItemRepository.getNewItems(sortingMode, maxAge);
            }
        });
    }

    public LiveData<List<CloudItem>> getNewItemsLiveDataForTab() {

        final long newItemsMaxAge = mAppPreferences.getNewItemsMaxAge();
        final long newItemsMaxAgeTimestamp = new Date().getTime() - newItemsMaxAge;

        final long lastVisitTimestamp = mNewItemsTabLastVisitTime;

        final long resultingTimestamp = Math.max(newItemsMaxAgeTimestamp, lastVisitTimestamp);

        return mCloudItemRepository.getNewItemsSimple(resultingTimestamp);
    }


    public LiveData<ListState> getListStateLiveData() {
        return mListStateMutableLiveData;
    }

    public LiveData<TextMessage> getToastLiveData() {
        return mTextMessageSingleLiveEvent;
    }


    public void refreshList() {
        if (0 == mCloudItemRepository.getExistingItemsCount())
            loadInitialList();
        else
            loadNewItems();
    }

    public void clearDB() {
        mCloudItemRepository.deleteAllItems();
    }


    private void loadInitialList() {

        if (mIsBusy.get()) {
            sendToast(new SimpleTextMessage(R.string.is_busy));
            return;
        }

        mCompositeDisposable.add(
            mUpdatesFetcher.fetchAllPhotos()

                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())

                    .doOnSubscribe(d -> {
                        mIsBusy.set(true);
                        setBusyListState(R.string.loading_list);
                    })
                    .doOnTerminate(() -> {
                        mIsBusy.set(false);
                    })
                    .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                        @Override
                        public void onSuccess(List<CloudItem> cloudItemList) {
                            setIdleListState();
                            clearDB();
                            processInitialList(cloudItemList);
                        }

                        @Override
                        public void onError(Throwable e) {
                            setErrorListState(e);
                        }
                    })
            );
    }

    private void loadNewItems() {

        final Single<List<CloudItem>> checkingSingle = (isReverseSortingMode()) ?
                mListingRepository.checkForNewInReverseSortingMode() :
                mListingRepository.checkForNewInDirectSortingMode();

        mCompositeDisposable.add(
                checkingSingle
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())

                        .doOnSubscribe(s -> {
                            setBusyListState(R.string.checking_for_new_items);
                        })
                        .doOnTerminate(this::setIdleListState)

                        .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                            @Override
                            public void onSuccess(List<CloudItem> cloudItemList) {
                                increaseAllItemsDisplayWindow(cloudItemList.size());
                                sendToast(new PluralTextMessage(R.plurals.new_elements, cloudItemList.size()));
                            }

                            @Override
                            public void onError(Throwable e) {
                                setErrorListState(e);
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );
    }



    // Метод сохранения временных меток
    public void saveNewItemsSeeingTime() {
        mTimeRepository.saveNewItemsSeeingTime();
    }


    // Метод внутренней подписки на List<CloudItem>
    private void subscribeToListChanges() {
        mCloudItemRepository.getDownloadLinkNeedingItems().observeForever(this::onDownloadLinkNeedingListChanged);
        mCloudItemRepository.getPreviewNeedingItems().observeForever(this::onPreviewNeedingListChanged);
//        mCloudItemRepository.getImageNeedingItems().observeForever(this::onImageNeedingListChanged);
        mCloudItemRepository.getSoundInfoNeedingItem().observeForever(this::onSoundFileNeedingListChanged);
    }

    private void unsubscribeFromListChanges() {
        mCloudItemRepository.getDownloadLinkNeedingItems().removeObserver(this::onDownloadLinkNeedingListChanged);
        mCloudItemRepository.getPreviewNeedingItems().removeObserver(this::onPreviewNeedingListChanged);
//        mCloudItemRepository.getImageNeedingItems().removeObserver(this::onImageNeedingListChanged);
        mCloudItemRepository.getSoundInfoNeedingItem().removeObserver(this::onSoundFileNeedingListChanged);
    }


    private void onPreviewNeedingListChanged(List<CloudItemPreviewInfo> list) {
        for (CloudItemPreviewInfo cloudItemPreviewInfo : list)
            mPreviewDownloadStarter.loadPreviewFor(cloudItemPreviewInfo);
    }

    private void onDownloadLinkNeedingListChanged(List<CloudItemDownloadLinkInfo> list) {
        for (CloudItemDownloadLinkInfo cloudItemDownloadLinkInfo : list)
            mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItemDownloadLinkInfo);
    }

    private void onImageNeedingListChanged(List<CloudItemImageInfo> list) {
        throw new RuntimeException("Отключено");
        /*for (CloudItemImageInfo cloudItemImageInfo : list)
            mImageDownloadingStarter.loadImageFor(cloudItemImageInfo);*/
    }

    private void onSoundFileNeedingListChanged(List<CloudItemSoundFileInfo> list) {
        for (CloudItemSoundFileInfo cloudItemSoundFileInfo : list) {
//            mSoundDownloadingStarter.getSoundInfo(cloudItemSoundFileInfo);
            mSoundCheckerStarter.checkSoundExists(cloudItemSoundFileInfo);
        }
    }

    private void processInitialList(List<CloudItem> cloudItemList) {
        for (CloudItem cloudItem : cloudItemList) {
            if (mCloudItemRepository.hasItem(cloudItem.name)) {
                if (mCloudItemRepository.itemIsChanged(cloudItem))
                    mCloudItemRepository.update(cloudItem);
            }
            else {
                try {
                    mCloudItemRepository.addItem(cloudItem);
                }
                catch (Exception e) {
                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                }
            }
        }
    }

    private int processUpdatesList(List<CloudItem> cloudItemList) {
        mCloudItemRepository.addList(cloudItemList);
        return cloudItemList.size();
    }



    private void sendToast(TextMessage textMessage) {
        mTextMessageSingleLiveEvent.setValue(textMessage);
    }


    private void setIdleListState() {
        setListState(new IdleListState());
    }

    private void setBusyListState(@StringRes int messageId) {
        setListState(new BusyListState(messageId));
    }

    private void setErrorListState(Throwable t) {
        setListState(new ErrorListState(t));
    }

    private void setListState(ListState state) {
        mListStateMutableLiveData.postValue(state);
    }

    public void setSortingMode(SortingMode sortingMode) {
        mSortingMode = sortingMode;
        mSortingModeMutableLiveData.setValue(mSortingMode);
    }

    public void setNewItemsTabLastVisitTime(long time) {
        mNewItemsTabLastVisitTime = time;
    }


    public void probe() {
//        mCloudItemRepository.probeCloudItemImageInfo();
    }


    public void loadMoreOnAllItems(@Nullable CloudItem lastItemInList) {

        // FIXME: просто загружать, как в начале
        if (null == lastItemInList) {
            Log.e(TAG, "mLastItemInList == null");
            sendToast(new SimpleTextMessage(R.string.error));
            return;
        }

        final SortingMode currentSortingMode = mSortingModeMutableLiveData.getValue();

        if (null == currentSortingMode) {
            Log.e(TAG, "Current sorting mode is null");
            sendToast(new SimpleTextMessage(R.string.error));
            return;
        }

        Single<List<CloudItem>> loadItemsSingle = isReverseSortingMode() ?
                mListingRepository.loadMoreInReverseSorting(lastItemInList, LimitsConfig.LISTING_LIMIT) :
                mListingRepository.loadMoreInDirectSorting(lastItemInList, LimitsConfig.LISTING_LIMIT);

        mCompositeDisposable.add(
                loadItemsSingle
                        .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                            @Override
                            public void onSuccess(List<CloudItem> cloudItems) {
                                increaseAllItemsDisplayWindow(cloudItems.size());
                            }

                            @Override
                            public void onError(Throwable e) {
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                                sendToast(new SimpleTextMessage(R.string.error));
                            }
                        })
        );
    }


    private boolean isReverseSortingMode() {
        return SortingMode.TIME_REVERSE.equals(mSortingMode);
    }

    public void increaseAllItemsDisplayWindow(int amount) {

        final ListingParams newListingParams = new ListingParams(
                mCurrentListingParams.sortingMode,
                mCurrentListingParams.displayWindow + amount
        );

        mCurrentListingParams = newListingParams;
        mListingParamsMutableLiveData.setValue(newListingParams);
    }
}
