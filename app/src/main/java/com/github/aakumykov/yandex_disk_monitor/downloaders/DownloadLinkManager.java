package com.github.aakumykov.yandex_disk_monitor.downloaders;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repositories.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.yandex_disk_adapter.YandexDiskAdapter;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class DownloadLinkManager {

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final CloudItemRepository mCloudItemRepository;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public DownloadLinkManager(YandexDiskAdapter yandexDiskAdapter,
                               CloudItemRepository cloudItemRepository
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mCloudItemRepository = cloudItemRepository;
    }

    public void fetchDownloadURLFor(CloudItem cloudItem) {

        if (!OpState.isIdle(cloudItem.getDownloadLinkState()))
            return;

        mCompositeDisposable.add(
                mYandexDiskAdapter.getDownloadLink(
                        cloudItem.resourceKey,
                        cloudItem.resourcePath
                )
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