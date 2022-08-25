package com.github.aakumykov.yandex_disk_monitor.cloud_items.view_model;

import android.util.Log;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.CloudItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.util.List;
import java.util.stream.Collectors;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableCompletableObserver;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class FragmentViewModel extends BasicViewModel {

    private static final String TAG = FragmentViewModel.class.getSimpleName();
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final YandexDiskAdapter mYandexDiskAdapter;
    private final CloudItemsDAO mCloudItemsDAO;

    public FragmentViewModel(YandexDiskAdapter yandexDiskAdapter, CloudItemsDAO cloudItemsDAO) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mCloudItemsDAO = cloudItemsDAO;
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

        for (CloudItem oneItem : cloudItemList)
            saveItemInDb(oneItem);
    }

    private void saveItemInDb(CloudItem oneItem) {
        mCompositeDisposable.add(
                mCloudItemsDAO.addItem(oneItem)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeWith(new DisposableCompletableObserver() {
                            @Override
                            public void onComplete() {
                                Log.d(TAG, "onComplete() called");
                            }

                            @Override
                            public void onError(Throwable e) {
                                sendErrorEvent(e);
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );
    }

    private List<CloudItem> resourceList2cloutItemList(List<Resource> resourceList) {
        return resourceList.stream().map(resource -> new CloudItem(
                        resource.getPublicKey(),
                        resource.getName(),
                        resource.isDir(),
                        resource.getPublicUrl(),
                        resource.getPreview(),
                        resource.getModified().getTime()
                ))
                .collect(Collectors.toList());
    }
}
