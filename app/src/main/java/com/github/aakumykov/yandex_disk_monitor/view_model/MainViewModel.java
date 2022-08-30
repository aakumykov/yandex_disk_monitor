package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.retrofit_rx_file_downloader.RetrofitRxFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.room.dao.CloudItemsDAO;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class MainViewModel extends BasicViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final CloudItemsDAO mItemsDAO;
    private final Observer<List<CloudItem>> mCloudItemObserver;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final String mSessionId = UUID.randomUUID().toString();
    private RetrofitRxFileDownloader mRxFileDownloader;

    public MainViewModel(YandexDiskAdapter yandexDiskAdapter,
                         CloudItemsDAO itemsDAO,
                         RetrofitRxFileDownloader rxFileDownloader
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mItemsDAO = itemsDAO;
        mRxFileDownloader = rxFileDownloader;

        mCloudItemObserver = new Observer<List<CloudItem>>() {
            @Override
            public void onChanged(List<CloudItem> cloudItemList) {
                onItemListChanged(cloudItemList);
            }
        };
        mItemsDAO.getAllItems().observeForever(mCloudItemObserver);
    }


    private void onItemListChanged(List<CloudItem> cloudItemList) {
        for (CloudItem cloudItem : cloudItemList)
            processItem(cloudItem);
    }

    private void processItem(CloudItem item) {

        if (item.isProcessingNow(mSessionId))
            return;

        if (item.hasError())
            return;

        if (!item.hasDownloadURL())
            getDownloadURL(item);
        else
            downloadImage(item);
    }

    private void getDownloadURL(CloudItem item) {

        mItemsDAO.markAsProcessing(item, mSessionId);

        mCompositeDisposable.add(
                mYandexDiskAdapter.getDownloadLink(item.resourceKey, item.path)
                .subscribeOn(Schedulers.io())
                        .subscribeWith(new DisposableSingleObserver<String>() {
                            @Override
                            public void onSuccess(String url) {
                                mItemsDAO.markHasDownloadURL(item, url);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mItemsDAO.markHasError(item, ExceptionUtils.getErrorMessage(e));
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );
    }

    private void downloadImage(CloudItem cloudItem) {

        // TODO: заменить mRxFileDownloader на интерфейс

        mItemsDAO.markAsProcessing(cloudItem, mSessionId);

        if (null != cloudItem.downloadURL)
            mCompositeDisposable.add(
                    mRxFileDownloader.loadFile(cloudItem.downloadURL)
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread())

                            .subscribeWith(new DisposableSingleObserver<File>() {
                                @Override
                                public void onSuccess(File file) {
                                    Log.d(TAG, "Файл загружен: "+file);
                                    mItemsDAO.markHasLocalFile(cloudItem, file.getAbsolutePath());
                                }

                                @Override
                                public void onError(Throwable e) {
                                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                                    mItemsDAO.markHasError(cloudItem, ExceptionUtils.getErrorMessage(e));
                                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                                }
                            })
            );
        else
            Log.e(TAG, "downloadImage: item hs no downloadURL: "+cloudItem);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mItemsDAO.getAllItems().removeObserver(mCloudItemObserver);
    }

    public LiveData<List<CloudItem>> getList() {
        return mItemsDAO.getAllItems();
    }


    public void refreshList() {
        mCompositeDisposable.add(

            mYandexDiskAdapter
                    .listRemoteDirNative("https://disk.yandex.ru/d/4OohquFasKZBE", null)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .doOnSubscribe(d -> {
                        setProgressPageState(R.string.refreshing_list);
                    })
                    .subscribeWith(new DisposableSingleObserver<List<Resource>>() {
                        @Override
                        public void onSuccess(List<Resource> resourceList) {
                            setIdlePageState();
                            processResourceList(resourceList);
                        }

                        @Override
                        public void onError(Throwable e) {
                            setErrorPageState(e);
                        }
                    })
        );
    }

    private void processResourceList(List<Resource> resourceList) {

        List<CloudItem> cloudItemList = resourceList2cloutItemList(resourceList);

        for (CloudItem cloudItem : cloudItemList) {
            if (mItemsDAO.hasItem(cloudItem.name)) {
                if (mItemsDAO.itemIsChanged(cloudItem)) {
                    mItemsDAO.update(cloudItem);
                }
            }
            else {
                mItemsDAO.addItem(cloudItem);
            }
        }
    }

    private List<CloudItem> resourceList2cloutItemList(List<Resource> resourceList) {
        return resourceList.stream().map(resource -> new CloudItem(
                        resource.getName(),
                        CloudItem.State.INITIAL,
                        mSessionId,
                        resource.getPublicKey(),
                        resource.getPath().getPath(),
                        resource.isDir(),
                        resource.getPublicUrl(),
                        resource.getPreview(),
                        null,
                        resource.getCreated().getTime(),
                        resource.getModified().getTime(),
                        null))
                .collect(Collectors.toList());
    }

    public void clearDB() {
        mItemsDAO.deleteAllItems();
    }
}
