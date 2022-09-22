package com.github.aakumykov.yandex_disk_monitor.interfaces;

import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;

public interface ImageDisplayer {
    void goToDisplayImage(CloudItem cloudItem);
}
