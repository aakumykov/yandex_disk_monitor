package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

public class CloudItemSoundFileInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;

    @Nullable
    @ColumnInfo(name = "sound_file_name")
    private final String mSoundFileName;

    @NonNull
    @ColumnInfo(name = "sound_downloading_state")
    private final OpState mSoundDownloadingState;

    @Nullable
    @ColumnInfo(name = "sound_downloading_error")
    private final String mSoundDownloadingError;


    public CloudItemSoundFileInfo(@NonNull String name
            , @NonNull String id
            , @Nullable String soundFileName
            , @NonNull OpState soundDownloadingState
            , @Nullable String soundDownloadingError
    ) {
        this.name = name;
        this.id = id;
        mSoundFileName = soundFileName;
        mSoundDownloadingState = soundDownloadingState;
        mSoundDownloadingError = soundDownloadingError;
    }


    @Nullable
    public String getSoundFileName() {
        return mSoundFileName;
    }

    @NonNull
    public OpState getSoundDownloadingState() {
        return mSoundDownloadingState;
    }

    @Nullable
    public String getSoundDownloadingError() {
        return mSoundDownloadingError;
    }
}
