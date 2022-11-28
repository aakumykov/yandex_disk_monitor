package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;

public class CloudItemSoundFileInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;


    public CloudItemSoundFileInfo(@NonNull String name, @NonNull String id) {
        this.name = name;
        this.id = id;
    }

    public CloudItemSoundFileInfo(@NonNull CloudItem cloudItem) {
        this.name = cloudItem.name;
        this.id = cloudItem.id;
    }
}
