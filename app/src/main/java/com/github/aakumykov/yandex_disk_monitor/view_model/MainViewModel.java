package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.util.Log;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.downloaders.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.PluralTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.use_case_like.UpdatesChecker;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class MainViewModel extends BasicViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();

    private final CloudAdapter<Resource> mCloudAdapter;
    private final CloudItemRepository mCloudItemRepository;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final PreviewDownloadManager mPreviewDownloadManager;
    private final DownloadLinkManager mDownloadLinkManager;
    private final ImageDownloadManager mImageDownloadManager;
    private final AtomicBoolean mIsBusy = new AtomicBoolean(false);
    private final UpdatesChecker mUpdatesChecker;

    public MainViewModel(CloudAdapter<Resource> cloudAdapter,
                         CloudItemRepository cloudItemRepository,
                         PreviewDownloadManager previewDownloadManager,
                         DownloadLinkManager downloadLinkManager,
                         ImageDownloadManager imageDownloadManager,
                         UpdatesChecker updatesChecker
    ) {
        mCloudAdapter = cloudAdapter;
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadManager = previewDownloadManager;
        mDownloadLinkManager = downloadLinkManager;
        mImageDownloadManager = imageDownloadManager;
        mUpdatesChecker = updatesChecker;

        // FIXME: заменить на репозитоний
        mCloudItemRepository.getAllItems().observeForever(this::onItemListChanged);
    }


    @Override
    protected void onCleared() {
        super.onCleared();

        mCloudItemRepository.getAllItems().removeObserver(this::onItemListChanged);

        mCompositeDisposable.dispose();

        mPreviewDownloadManager.dispose();
        mDownloadLinkManager.dispose();
        mImageDownloadManager.dispose();
    }


    public LiveData<List<CloudItem>> getAllItemsLiveData() {
        return mCloudItemRepository.getAllItems();
    }

    public void loadInitialList() {

        if (mIsBusy.get())
            return;

        final String resourceKey = "https://disk.yandex.ru/d/nYrrXKyv9cGUfQ";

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
                            setProgressPageState(R.string.loading_list);
                        })
                        .doOnTerminate(() -> {
                            mIsBusy.set(false);
                        })
                        .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                            @Override
                            public void onSuccess(List<CloudItem> cloudItemList) {
                                setIdlePageState();
                                clearDB();
                                processInitialList(cloudItemList);
                            }

                            @Override
                            public void onError(Throwable e) {
                                setErrorPageState(e);
                            }
                        })
        );

    }

    public void refreshList() {

        if (mIsBusy.get()) {
            sendMessageEvent(new SimpleTextMessage(R.string.is_busy));
            return;
        }

        mCompositeDisposable.add(
                mUpdatesChecker.fetchNewPhoto()

                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())

                        .doOnSubscribe(d -> {
                            setProgressPageState(R.string.checking_for_new_items);
                            mIsBusy.set(true);
                        })
                        .doOnTerminate(() -> {
                            mIsBusy.set(false);
                        })
                        .subscribeWith(new DisposableSingleObserver<Integer>() {
                            @Override
                            public void onSuccess(Integer integer) {
                                setIdlePageState();
                                sendMessageEvent(new PluralTextMessage(R.plurals.new_elements, integer));
                            }

                            @Override
                            public void onError(Throwable e) {
                                setErrorPageState(e);
                            }
                        })
        );
    }

    public void clearDB() {
        mCloudItemRepository.deleteAllItems();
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

    public LiveData<List<CloudItem>> getNewItemsLiveData(long lastLaunchTime) {
        return mCloudItemRepository.getNewItems(lastLaunchTime);
    }
}
