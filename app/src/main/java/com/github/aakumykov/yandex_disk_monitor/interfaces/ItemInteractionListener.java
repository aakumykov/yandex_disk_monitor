package com.github.aakumykov.yandex_disk_monitor.interfaces;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public interface ItemInteractionListener {
    void onItemClicked(CloudItem cloudItem);
    boolean onItemLongClicked(CloudItem cloudItem);

    void onItemTouchedDown(CloudItem cloudItem);
    void onItemTouchedUp(CloudItem cloudItem);

    // TODO: выделить это в отдельный интерфейс
    void onItemStateClicked(CloudItem cloudItem);
    void onRecordClicked(CloudItem cloudItem);
    void onSoundIconClicked(CloudItem cloudItem);
}
