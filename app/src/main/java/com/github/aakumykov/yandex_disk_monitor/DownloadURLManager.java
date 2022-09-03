package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.OpState;
import com.github.aakumykov.yandex_disk_monitor.view_model.ItemRepository;

import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;

public class DownloadURLManager {

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final ItemRepository mItemRepository;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public DownloadURLManager(YandexDiskAdapter yandexDiskAdapter,
                              ItemRepository itemRepository
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mItemRepository = itemRepository;
    }

    public void fetchDownloadURLFor(CloudItem cloudItem) {

        mCompositeDisposable.add(
                mYandexDiskAdapter.getDownloadLink(
                        cloudItem.resourceKey,
                        cloudItem.resourcePath
                )
                        .doOnSubscribe(d -> {
                            mItemRepository.setDownloadLinkState(cloudItem, OpState.BUSY);
                        })
                        .subscribeWith(new DisposableSingleObserver<String>() {
                            @Override
                            public void onSuccess(String url) {
                                mItemRepository.setDownloadLinkState(cloudItem, OpState.SUCCESS);
                                mItemRepository.setDownloadLink(cloudItem, url);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mItemRepository.setDownloadLinkState(cloudItem, OpState.ERROR);
                                mItemRepository.setDownloadLink(cloudItem, null);
                            }
                        })
        );
    }
}