package com.github.aakumykov.yandex_disk_monitor.dagger2;

import android.content.Context;

import androidx.lifecycle.LifecycleOwner;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactoryNew;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;

import dagger.assisted.AssistedFactory;

@AssistedFactory
public interface ItemViewHolderFactoryNewAssistedFactory {
    ItemViewHolderFactoryNew create(Context fragmentContext,
                                    LifecycleOwner mLifecycleOwner,
                                    ItemClickCallback itemClickCallback);
}
