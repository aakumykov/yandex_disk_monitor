package com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.pager_recyclerview;

import android.view.View;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public interface ItemClickCallback {
    void onItemClicked(View itemView, CloudItem cloudItem);
    void onItemErrorClicked(View itemView, CloudItem cloudItem);
}
