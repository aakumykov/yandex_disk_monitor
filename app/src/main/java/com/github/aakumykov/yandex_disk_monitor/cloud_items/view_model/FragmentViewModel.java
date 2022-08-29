package com.github.aakumykov.yandex_disk_monitor.cloud_items.view_model;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.dao.CloudItemsDAO;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.util.List;
import java.util.stream.Collectors;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class FragmentViewModel extends BasicViewModel {

    private static final String TAG = FragmentViewModel.class.getSimpleName();
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final YandexDiskAdapter mYandexDiskAdapter;
    private final CloudItemsDAO mCloudItemsDAO;
    private final Observer<List<CloudItem>> mCloudItemObserver;

    public FragmentViewModel(YandexDiskAdapter yandexDiskAdapter, CloudItemsDAO cloudItemsDAO) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mCloudItemsDAO = cloudItemsDAO;

        mCloudItemObserver = new Observer<List<CloudItem>>() {
            @Override
            public void onChanged(List<CloudItem> cloudItemList) {
                onItemListChanged(cloudItemList);
            }
        };
        mCloudItemsDAO.getAllItems().observeForever(mCloudItemObserver);
    }

    private void onItemListChanged(List<CloudItem> cloudItemList) {

        // FIXME: специальная ошибка, а не общая

        for (CloudItem cloudItem : cloudItemList)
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
            }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mCloudItemsDAO.getAllItems().removeObserver(mCloudItemObserver);
    }

    public LiveData<List<CloudItem>> getList() {
        return mCloudItemsDAO.getAllItems();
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
            if (mCloudItemsDAO.hasItem(cloudItem.name)) {
                if (mCloudItemsDAO.itemIsChanged(cloudItem)) {
                    mCloudItemsDAO.update(cloudItem);
                }
            }
            else {
                mCloudItemsDAO.addItem(cloudItem);
            }
        }
    }

    private List<CloudItem> resourceList2cloutItemList(List<Resource> resourceList) {
        return resourceList.stream().map(resource -> new CloudItem(
                        resource.getName(),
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
        mCloudItemsDAO.deleteAllItems();
    }
}
