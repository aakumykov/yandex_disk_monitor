package com.github.aakumykov.yandex_disk_monitor.dagger2;

import android.content.Context;

import androidx.lifecycle.LifecycleOwner;

import com.github.aakumykov.yandex_disk_monitor.item_viewing.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;

import dagger.assisted.AssistedFactory;

@AssistedFactory
public interface ItemViewHolderFactoryNewAssistedFactory {
    ItemViewHolderFactory create(Context fragmentContext,
                                 LifecycleOwner mLifecycleOwner,
                                 ItemClickCallback itemClickCallback);
}
