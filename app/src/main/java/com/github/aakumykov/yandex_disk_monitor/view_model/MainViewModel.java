package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.room.dao.CloudItemsDAO;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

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


    public MainViewModel(YandexDiskAdapter yandexDiskAdapter,
                         CloudItemsDAO itemsDAO
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mItemsDAO = itemsDAO;

        mCloudItemObserver = new Observer<List<CloudItem>>() {
            @Override
            public void onChanged(List<CloudItem> cloudItemList) {
                onItemListChanged(cloudItemList);
            }
        };
        mItemsDAO.getAllItems().observeForever(mCloudItemObserver);
    }


    private void onItemListChanged(List<CloudItem> cloudItemList) {

        // FIXME: специальная ошибка, а не общая

        /*for (CloudItem cloudItem : cloudItemList)
            if (null == cloudItem.downloadURL && null == cloudItem.errorMessage) {

                Log.d(TAG, "Получаем downloadURL для: "+cloudItem.downloadURL);

                mCompositeDisposable.add(
                        mYandexDiskAdapter.getDownloadLink(cloudItem.resourceKey, cloudItem.path)
                                .subscribeOn(Schedulers.io())
                                .subscribeWith(new DisposableSingleObserver<String>() {
                                    @Override
                                    public void onSuccess(String s) {
                                        mCloudItemsDAO.markAsDownloadURL(cloudItem.name, s);
                                        Log.d(TAG, "name: " + cloudItem.name + ", downloadURL: " + cloudItem.downloadURL);
                                    }

                                    @Override
                                    public void onError(Throwable e) {
                                        mCloudItemsDAO.markAsError(cloudItem.name, ExceptionUtils.getErrorMessage(e));
                                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                                    }
                                })
                );
            }*/

        for (CloudItem cloudItem : cloudItemList)
            processItem(cloudItem);
    }

    private void processItem(CloudItem item) {

        if (item.isProcessingNow(mSessionId))
            return;

        if (!item.hasDownloadURL())
            getDownloadURL(item);
        else
            downloadImage(item);
    }

    private void getDownloadURL(CloudItem item) {

        mItemsDAO.markAsProcessing(item.name, mSessionId);

        mCompositeDisposable.add(
                mYandexDiskAdapter.getDownloadLink(item.resourceKey, item.path)
                .subscribeOn(Schedulers.io())
                        .subscribeWith(new DisposableSingleObserver<String>() {
                            @Override
                            public void onSuccess(String url) {
                                mItemsDAO.markHasDownloadURL(item.name, url);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mItemsDAO.markHasError(item.name, ExceptionUtils.getErrorMessage(e));
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );
    }

    private void downloadImage(CloudItem item) {
        /*mCompositeDisposable.add(
                ImageDownloader.loadImage(item.downloadURL)
                        .subscribeOn(Schedulers.io())
                        .subscribeWith(new DisposableSingleObserver<File>() {
                            @Override
                            public void onSuccess(File file) {
                                mItemsDAO.markHasDownloadURL();
                            }

                            @Override
                            public void onError(Throwable e) {
                                mItemsDAO.markAsError(item.name, ExceptionUtils.getErrorMessage(e));
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );*/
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
                        resource.getCreated().getTime(),
                        resource.getModified().getTime(),
                        null))
                .collect(Collectors.toList());
    }

    public void clearDB() {
        mItemsDAO.deleteAllItems();
    }
}
