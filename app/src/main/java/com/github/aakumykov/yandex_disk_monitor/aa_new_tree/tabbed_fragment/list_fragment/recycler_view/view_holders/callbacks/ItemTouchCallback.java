package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.view_holders.callbacks;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemTouchCallback {
    public abstract void onItemTouchedDown(CloudItem cloudItem);
    public abstract void onItemTouchMove(CloudItem cloudItem);
    public abstract void onItemTouchedUp(CloudItem cloudItem);
}
