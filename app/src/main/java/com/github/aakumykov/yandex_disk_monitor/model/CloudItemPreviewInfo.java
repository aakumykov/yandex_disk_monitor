package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

public class CloudItemPreviewInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;

    @NonNull
    @ColumnInfo(name = "preview_state")
    public OpState previewState;

    @Nullable
    @ColumnInfo(name = "preview_url")
    public final String previewURL;

    @Nullable
    @ColumnInfo(name = "preview_file_path")
    public final String previewFilePath;

    @Nullable
    @ColumnInfo(name = "preview_error")
    public final String previewError;


    public CloudItemPreviewInfo(@NonNull String name
            , @NonNull String id
            , @NonNull OpState previewState
            , @Nullable String previewURL
            , @Nullable String previewFilePath
            , @Nullable String previewError
    ) {
        this.name = name;
        this.id = id;
        this.previewState = previewState;
        this.previewURL = previewURL;
        this.previewFilePath = previewFilePath;
        this.previewError = previewError;
    }

    @NonNull @Override
    public String toString() {
        return "CloudItemPreviewInfo{" +
                "name='" + name + '\'' +
                ", previewState=" + previewState +
                ", previewFilePath='" + previewFilePath + '\'' +
                ", previewError='" + previewError + '\'' +
                '}';
    }
}
