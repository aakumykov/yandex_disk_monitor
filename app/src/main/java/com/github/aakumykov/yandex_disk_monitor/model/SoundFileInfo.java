package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;

public class SoundFileInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;


    public SoundFileInfo(@NonNull String name, @NonNull String id) {
        this.name = name;
        this.id = id;
    }

    public SoundFileInfo(@NonNull CloudItem cloudItem) {
        this.name = cloudItem.name;
        this.id = cloudItem.id;
    }

    @Override @NonNull
    public String toString() {
        return "SoundFileInfo{" +
                "name='" + name + '\'' +
                ", id='" + id + '\'' +
                '}';
    }
}
