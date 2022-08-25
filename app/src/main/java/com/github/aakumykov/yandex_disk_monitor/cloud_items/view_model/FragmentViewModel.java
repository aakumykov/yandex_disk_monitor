package com.github.aakumykov.yandex_disk_monitor.cloud_items.view_model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;
import com.yandex.disk.rest.json.Resource;

import java.util.List;
import java.util.stream.Collectors;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class FragmentViewModel extends BasicViewModel {

    private final MutableLiveData<List<CloudItem>> mListMutableLiveData = new MutableLiveData<>();
    private final YandexDiskAdapter mYandexDiskAdapter;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public FragmentViewModel(YandexDiskAdapter yandexDiskAdapter) {
        mYandexDiskAdapter = yandexDiskAdapter;
    }

    public LiveData<List<CloudItem>> getList() {
        return App.getAppDatabase().getCloudItemsDAO().getAllItems();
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

        mListMutableLiveData.postValue(

                resourceList.stream().map(resource -> {
                            return new CloudItem(
                                    resource.getMd5(),
                                    resource.getName(),
                                    resource.isDir(),
                                    resource.getPublicUrl(),
                                    resource.getPreview(),
                                    resource.getModified().getTime()
                            );
                        })
                        .collect(Collectors.toList())
        );
    }
}
