package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;

public class SoundFileInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;

    @NonNull
    @ColumnInfo(name = "sound_file_state")
    public final SoundFileState soundFileState;

    @Nullable
    @ColumnInfo(name = "sound_file_error")
    public final String soundFileError;


    public SoundFileInfo(@NonNull String name, @NonNull String id,
                         @NonNull SoundFileState soundFileState, @Nullable String soundFileError) {
        this.name = name;
        this.id = id;
        this.soundFileState = soundFileState;
        this.soundFileError = soundFileError;
    }

    public SoundFileInfo(@NonNull CloudItem cloudItem) {
        this(cloudItem.name,
                cloudItem.id,
                cloudItem.getSoundFileState(),
                cloudItem.getSoundFileError()
        );
    }
}
