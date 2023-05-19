package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview;

import android.view.View;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public interface ItemClickCallback {
    void onItemClicked(View itemView, CloudItem cloudItem);
}
