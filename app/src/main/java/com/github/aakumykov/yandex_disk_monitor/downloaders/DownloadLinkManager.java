package com.github.aakumykov.yandex_disk_monitor.downloaders;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class DownloadLinkManager {

    private final CloudAdapter<Resource> mCloudAdapter;
    private final CloudItemRepository mCloudItemRepository;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public DownloadLinkManager(CloudAdapter<Resource> cloudAdapter,
                               CloudItemRepository cloudItemRepository
    ) {
        mCloudAdapter = cloudAdapter;
        mCloudItemRepository = cloudItemRepository;
    }

    public void fetchDownloadURLFor(CloudItem cloudItem) {

        if (!OpState.isIdle(cloudItem.getDownloadLinkState()))
            return;

        YandexDiskRequestParams yandexDiskRequestParams = new YandexDiskRequestParams(
                        cloudItem.resourceKey,
                        cloudItem.resourcePath);

        mCompositeDisposable.add(
                mCloudAdapter.getDownloadLink(yandexDiskRequestParams)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())

                        .doOnSubscribe(d -> {
                            mCloudItemRepository.setDownloadLinkState(cloudItem, OpState.BUSY);
                        })
                        .subscribeWith(new DisposableSingleObserver<String>() {
                            @Override
                            public void onSuccess(String url) {
                                mCloudItemRepository.setDownloadLinkState(cloudItem, OpState.SUCCESS);
                                mCloudItemRepository.setDownloadLink(cloudItem, url);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mCloudItemRepository.setDownloadLinkError(cloudItem, ExceptionUtils.getErrorMessage(e));
                            }
                        })
        );
    }

    public void dispose() {
        mCompositeDisposable.dispose();
    }
}