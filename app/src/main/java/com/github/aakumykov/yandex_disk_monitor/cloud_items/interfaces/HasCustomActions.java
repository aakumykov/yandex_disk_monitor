package com.github.aakumykov.yandex_disk_monitor.cloud_items.interfaces;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.other.CustomMenuAction;

public interface HasCustomActions {

    CustomMenuAction[] getCustomActions();
}
