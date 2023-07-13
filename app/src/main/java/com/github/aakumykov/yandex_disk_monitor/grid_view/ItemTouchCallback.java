package com.github.aakumykov.yandex_disk_monitor.grid_view;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemTouchCallback {
    public abstract void onItemTouchedDown(CloudItem cloudItem);
    public abstract void onItemTouchMove(CloudItem cloudItem);
    public abstract void onItemTouchedUp(CloudItem cloudItem);
}
