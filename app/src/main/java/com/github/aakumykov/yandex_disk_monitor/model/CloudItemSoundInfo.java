package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

public class CloudItemSoundInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;

    @NonNull
    @ColumnInfo(name = "sound_state")
    private final OpState mSoundState;

    @Nullable
    @ColumnInfo(name = "sound_file_name")
    private final String mSoundFileName;

    @Nullable
    @ColumnInfo(name = "sound_error")
    private final String mSoundError;


    public CloudItemSoundInfo(@NonNull String name
            , @NonNull String id
            , @NonNull OpState soundState
            , @Nullable String soundFileName
            , @Nullable String soundError
    ) {
        this.name = name;
        this.id = id;
        mSoundState = soundState;
        mSoundFileName = soundFileName;
        mSoundError = soundError;
    }


    @NonNull
    public OpState getSoundState() {
        return mSoundState;
    }

    @Nullable
    public String getSoundFileName() {
        return mSoundFileName;
    }

    @Nullable
    public String getSoundError() {
        return mSoundError;
    }
}
