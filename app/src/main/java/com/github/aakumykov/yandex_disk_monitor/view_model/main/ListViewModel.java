package com.github.aakumykov.yandex_disk_monitor.view_model.main;

import android.util.Log;

import androidx.annotation.StringRes;
import androidx.arch.core.util.Function;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.downloaders.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.PluralTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.IdleListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class ListViewModel extends ViewModel {

    private static final String TAG = ListViewModel.class.getSimpleName();

    // FIXME: избавиться от Resource
    private final CloudAdapter<Resource> mCloudAdapter;
    private final CloudItemRepository mCloudItemRepository;

    private final PreviewDownloadManager mPreviewDownloadManager;
    private final DownloadLinkManager mDownloadLinkManager;
    private final ImageDownloadManager mImageDownloadManager;

    private final AtomicBoolean mIsBusy = new AtomicBoolean(false);
    private final UpdatesFetcher mUpdatesFetcher;

    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    private final MutableLiveData<ListState> mListStateMutableLiveData = new MutableLiveData<>();
    // TODO: перенести это в Activity...
    private final SingleLiveEvent<TextMessage> mTextMessageSingleLiveEvent = new SingleLiveEvent<>();
    private final TimeRepository mTimeRepository;
    private final AppPreferences mAppPreferences;

    private SortingMode mSortingMode = SortingMode.TIME_REVERSE;
    private final MutableLiveData<SortingMode> mSortingModeMutableLiveData =
            new MutableLiveData<>();


    public ListViewModel(CloudAdapter<Resource> cloudAdapter,
                         CloudItemRepository cloudItemRepository,
                         PreviewDownloadManager previewDownloadManager,
                         DownloadLinkManager downloadLinkManager,
                         ImageDownloadManager imageDownloadManager,
                         UpdatesFetcher updatesFetcher,
                         TimeRepository timeRepository,
                         AppPreferences appPreferences
    ) {
        mCloudAdapter = cloudAdapter;
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadManager = previewDownloadManager;
        mDownloadLinkManager = downloadLinkManager;
        mImageDownloadManager = imageDownloadManager;
        mUpdatesFetcher = updatesFetcher;
        mTimeRepository = timeRepository;
        mAppPreferences = appPreferences;

        mCloudItemRepository.getAllItemsSimple().observeForever(this::onItemListChanged);
    }


    @Override
    protected void onCleared() {
        super.onCleared();

        mCloudItemRepository.getAllItemsSimple().removeObserver(this::onItemListChanged);

        mCompositeDisposable.dispose();

        mPreviewDownloadManager.dispose();
        mDownloadLinkManager.dispose();
        mImageDownloadManager.dispose();
    }


    // Издатели всякого разного
    private LiveData<SortingMode> getSortingModeLiveData() {
        return mSortingModeMutableLiveData;
    }

    // TODO: старое, убрать
    public LiveData<List<CloudItem>> getAllItemsLiveData() {
        return Transformations.switchMap(getSortingModeLiveData(), new Function<SortingMode, LiveData<List<CloudItem>>>() {
            @Override
            public LiveData<List<CloudItem>> apply(SortingMode sortingMode) {
                return mCloudItemRepository.getAllItems(sortingMode);
            }
        });
    }

    public LiveData<List<CloudItem>> getNewItemsLiveData(long lastLaunchTime) {
        return mCloudItemRepository.getNewItems(lastLaunchTime);
    }


    public LiveData<ListState> getListStateLiveData() {
        return mListStateMutableLiveData;
    }

    public LiveData<TextMessage> getToastLiveData() {
        return mTextMessageSingleLiveEvent;
    }


    public LiveData<List<CloudItem>> getNewItemsLiveDataForTab() {
        long tabTime = mTimeRepository.getNewItemsSeeingTime();
        if (tabTime < 0)
            tabTime = mTimeRepository.getOldAppLaunchTime();
        return mCloudItemRepository.getNewItems(tabTime);
    }

    public LiveData<List<CloudItem>> getNewItemsLiveDataForApp() {
        return mCloudItemRepository.getNewItems(mAppPreferences.getNewItemsMaxAge());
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

        final String resourceKey = "https://disk.yandex.ru/d/nYrrXKyv9cGUfQ";

        // FIXME: отвязать от конкретики
        YandexDiskRequestParams requestParams = new YandexDiskRequestParams(
                resourceKey,
                null);

        mCompositeDisposable.add(
                mCloudAdapter
                        .getList(requestParams)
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
                            public void onError(Throwable t) {
                                setErrorListState(t);
                            }
                        })
        );

    }

    private void loadNewItems() {
        if (mIsBusy.get()) {
            sendToast(new SimpleTextMessage(R.string.is_busy));
            return;
        }

        mCompositeDisposable.add(
                mUpdatesFetcher.fetchNewPhotoWithNames()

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
                        })
        );
    }



    // Метод сохранения временных меток
    public void saveNewItemsSeeingTime() {
        mTimeRepository.saveNewItemsSeeingTime();
    }


    // Метод внутренней подписки на List<CloudItem>
    private void onItemListChanged(List<CloudItem> cloudItemList) {
        for (CloudItem cloudItem : cloudItemList) {

            if (!cloudItem.hasPreview())
                mPreviewDownloadManager.loadPreview(cloudItem);

            if (!cloudItem.hasDownloadLink())
                mDownloadLinkManager.fetchDownloadURLFor(cloudItem);

            if (!cloudItem.hasImage())
                    mImageDownloadManager.downloadImageForItem(cloudItem);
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
        mSortingModeMutableLiveData.postValue(mSortingMode);
    }
}
