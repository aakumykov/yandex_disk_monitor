package com.github.aakumykov.yandex_disk_monitor.downloaders;

import com.github.aakumykov.yandex_disk_monitor.adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repositories.ItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class DownloadLinkManager {

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final ItemRepository mItemRepository;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public DownloadLinkManager(YandexDiskAdapter yandexDiskAdapter,
                               ItemRepository itemRepository
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mItemRepository = itemRepository;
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
                                mItemRepository.setDownloadLinkError(cloudItem, ExceptionUtils.getErrorMessage(e));
                            }
                        })
        );
    }

    public void dispose() {
        mCompositeDisposable.dispose();
    }
}