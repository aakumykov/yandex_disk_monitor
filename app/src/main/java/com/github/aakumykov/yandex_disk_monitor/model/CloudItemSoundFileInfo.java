package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundState;

public class CloudItemSoundFileInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;

    @NonNull
    @ColumnInfo(name = "sound_state")
    private final SoundState mSoundState;

    @Nullable
    @ColumnInfo(name = "sound_error")
    private final String mSoundError;


    public CloudItemSoundFileInfo(@NonNull String name
            , @NonNull String id
            , @NonNull SoundState soundState
            , @Nullable String soundError
    ) {
        this.name = name;
        this.id = id;
        mSoundState = soundState;
        mSoundError = soundError;
    }


    @NonNull
    public SoundState getSoundState() {
        return mSoundState;
    }

    @Nullable
    public String getSoundError() {
        return mSoundError;
    }
}
