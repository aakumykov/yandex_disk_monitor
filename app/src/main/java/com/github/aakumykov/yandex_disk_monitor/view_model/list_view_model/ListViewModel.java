package com.github.aakumykov.yandex_disk_monitor.view_model.list_view_model;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.arch.core.util.Function;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.LimitsConfig;
import com.github.aakumykov.yandex_disk_monitor.download_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemDownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemImageInfo;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemPreviewInfo;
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
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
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

    private SortingMode mSortingMode = SortingMode.TIME_REVERSE;
    private final MutableLiveData<SortingMode> mSortingModeMutableLiveData = new MutableLiveData<>();

    private long mNewItemsTabLastVisitTime;

    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private Navigator mNavigator; // Устанавливать через сеттер после каждого поворота экрана!

//    private final List<CloudItem> mAllItemsList = new ArrayList<>();
    private final MutableLiveData<List<CloudItem>> mAllItemsLiveData2 = new MutableLiveData<>();

    // Количество элементов, отображаемых за раз на странице "Все фото". Увеличивается по мере того,
    // как пользователь подгружает список.
    private int mAllItemsDisplayWindow = LimitsConfig.LISTING_LIMIT;

    public int getAllItemsDisplayWindow() {
        return mAllItemsDisplayWindow;
    }

    public void increaseAllItemsDisplayWindow(int amount) {
        mAllItemsDisplayWindow += amount;
    }


    public ListViewModel(CloudItemRepository cloudItemRepository,
                         ListingRepository listingRepository,
                         UpdatesFetcher updatesFetcher,
                         TimeRepository timeRepository,
                         AppPreferences appPreferences,
                         PreviewDownloadStarter previewDownloadStarter,
                         DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                         ImageDownloadingStarter imageDownloadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mListingRepository = listingRepository;
        mUpdatesFetcher = updatesFetcher;
        mTimeRepository = timeRepository;
        mAppPreferences = appPreferences;
        mPreviewDownloadStarter = previewDownloadStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mImageDownloadingStarter = imageDownloadingStarter;

        mNewItemsTabLastVisitTime = mAppPreferences.getNewItemsMaxAge();

        subscribeToListChanges();
    }


    @Override
    protected void onCleared() {
        super.onCleared();

        mCloudItemRepository.getDownloadLinkNeedingItems().removeObserver(this::onDownloadLinkNeedingListChanged);
        mCloudItemRepository.getPreviewNeedingItems().removeObserver(this::onPreviewNeedingListChanged);
        mCloudItemRepository.getImageNeedingItems().removeObserver(this::onImageNeedingListChanged);

        mCompositeDisposable.dispose();
    }


    public void setNavigator(@NonNull Navigator navigator) {
        mNavigator = navigator;
    }

    // Издатели всякого разного
    private LiveData<SortingMode> getSortingModeLiveData() {
        return mSortingModeMutableLiveData;
    }

    // TODO: старое, убрать
    public LiveData<List<CloudItem>> getAllItemsLiveData(int displayWindow) {
        return Transformations.switchMap(getSortingModeLiveData(), new Function<SortingMode, LiveData<List<CloudItem>>>() {
            @Override
            public LiveData<List<CloudItem>> apply(SortingMode sortingMode) {
                if (SortingMode.TIME_REVERSE.equals(sortingMode))
                    return mListingRepository.getAllItemsFromNewToOld(displayWindow);
                else
                    return mListingRepository.getAllItemsFromOldToNew(displayWindow);
            }
        });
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

        if (mIsBusy.get()) {
            sendToast(new SimpleTextMessage(R.string.is_busy));
            return;
        }

        final CloudItem firstItem = mCloudItemRepository.getFirstItem(mAppPreferences.getIsDirectSortOrder());

        final Single<List<String>> gettingListSingle = /*(null != firstItem) ?
                mUpdatesFetcher.fetchNewPhotoBeforeItem(firstItem) :*/
                mUpdatesFetcher.fetchNewPhotoWithNames();

        final Disposable disposable = gettingListSingle

                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())

                        .doOnSubscribe(d -> {
                            setBusyListState(R.string.checking_for_new_items);
                            mIsBusy.set(true);
                        })
                        .doOnTerminate(() -> {
                            mIsBusy.set(false);
                        })
                        .subscribeWith(new DisposableSingleObserver<List<String>>() {
                            @Override
                            public void onSuccess(List<String> newItemsNameList) {
                                setIdleListState();
                                sendToast(new PluralTextMessage(R.plurals.new_elements, newItemsNameList.size()));
                            }

                            @Override
                            public void onError(Throwable e) {
                                setErrorListState(e);
                            }
                        });

        mCompositeDisposable.add(disposable);
    }



    // Метод сохранения временных меток
    public void saveNewItemsSeeingTime() {
        mTimeRepository.saveNewItemsSeeingTime();
    }


    // Метод внутренней подписки на List<CloudItem>
    private void subscribeToListChanges() {
//        mCloudItemRepository.getAllItemsSimple().observeForever(this::onItemListChanged);

        mCloudItemRepository.getDownloadLinkNeedingItems().observeForever(this::onDownloadLinkNeedingListChanged);
        mCloudItemRepository.getPreviewNeedingItems().observeForever(this::onPreviewNeedingListChanged);
        mCloudItemRepository.getImageNeedingItems().observeForever(this::onImageNeedingListChanged);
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
        for (CloudItemImageInfo cloudItemImageInfo : list)
            mImageDownloadingStarter.loadImageFor(cloudItemImageInfo);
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

    public void loadMoreOnAllItems() {

        /*final List<CloudItem> itemList = getAllItemsLiveData().getValue();

        if (null == itemList) {
            Log.e(TAG, "Список элементов пуст");
            sendToast(new SimpleTextMessage(R.string.error));
            return;
        }

        final SortingMode currentSortingMode = mSortingModeMutableLiveData.getValue();

        if (null == currentSortingMode) {
            Log.e(TAG, "Current sorting mode is null");
            sendToast(new SimpleTextMessage(R.string.error));
        }

        final CloudItem firstItemInList = itemList.get(0);
        final CloudItem lastItemInList = itemList.get(itemList.size()-1);

        mCompositeDisposable.add(
                mListingRepository.loadMoreAllItems(
                        mSortingModeMutableLiveData.getValue(),
                        firstItemInList,
                        lastItemInList
                )
                        .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                            @Override
                            public void onSuccess(List<CloudItem> cloudItems) {
                                mAllItemsList.addAll(cloudItems);
                                mAllItemsLiveData2.postValue(mAllItemsList);
                            }

                            @Override
                            public void onError(Throwable e) {
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                                sendToast(new SimpleTextMessage(R.string.error));
                            }
                        })
        );*/
    }

    public LiveData<List<CloudItem>> getAllItemsLiveData2() {
        return Transformations.switchMap(
                getSortingModeLiveData(),
                new Function<SortingMode, LiveData<List<CloudItem>>>() {
                    @Override
                    public LiveData<List<CloudItem>> apply(SortingMode sortingMode) {

                        List<CloudItem> list = mAllItemsLiveData2.getValue();

                        if (null != list) {
                            Collections.sort(list, new Comparator<CloudItem>() {
                                @Override
                                public int compare(CloudItem item1, CloudItem item2) {
                                    return isReverseSortingMode() ?
                                        Long.compare(item2.cTime, item1.cTime) :
                                        Long.compare(item1.cTime, item2.cTime);
                                }
                            });
                            mAllItemsLiveData2.postValue(list);
                        }

                        return mAllItemsLiveData2;
                    }
                }
        );
    }

    public void startLoadAllItems() {

        /*Single<List<CloudItem>> listSingle = (isReverseSortingMode()) ?
                mListingRepository.getAllItemsFromNewToOld(LimitsConfig.LISTING_LIMIT) :
                mListingRepository.getAllItemsFromOldToNew(LimitsConfig.LISTING_LIMIT);

        mCompositeDisposable.add(
                listSingle
                        .doOnSubscribe(s -> {
                            setBusyListState(R.string.loading_list);
                        })
                        .doOnTerminate(() -> {
                            setIdleListState();
                        })
                        .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                            @Override
                            public void onSuccess(List<CloudItem> cloudItems) {
//                                mAllItemsList.addAll(cloudItems);
                                mAllItemsLiveData2.postValue(cloudItems);
                            }

                            @Override
                            public void onError(Throwable e) {
                                setErrorListState(e);
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );*/
    }

    private boolean isReverseSortingMode() {
        return SortingMode.TIME_REVERSE.equals(mSortingMode);
    }
}
