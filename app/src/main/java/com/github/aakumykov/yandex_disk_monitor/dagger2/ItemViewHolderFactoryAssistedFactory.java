package com.github.aakumykov.yandex_disk_monitor.dagger2;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;

import dagger.assisted.AssistedFactory;

@AssistedFactory
public interface ItemViewHolderFactoryAssistedFactory {
    ItemViewHolderFactory create(ItemClickCallback itemClickCallback);
}
