package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

public class DownloadLinkInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;

    @Nullable
    @ColumnInfo(name = "download_link")
    public final String downloadLink;

    @NonNull
    @ColumnInfo(name = "download_link_state")
    public final OpState state;

    @Nullable
    @ColumnInfo(name = "download_link_error")
    public final String downloadLinkError;

    @ColumnInfo(name = "download_link_error_count")
    public final int downloadLinkErrorCount;

    @Nullable
    @ColumnInfo(name = "resource_key")
    public final String resourceKey;

    @Nullable
    @ColumnInfo(name = "resource_path")
    public final String resourcePath;


    public DownloadLinkInfo(@NonNull String name,
                            @NonNull String id,
                            @NonNull OpState state,
                            @Nullable String downloadLink,
                            @Nullable String downloadLinkError,
                            int downloadLinkErrorCount,
                            @Nullable String resourceKey,
                            @Nullable String resourcePath
    ) {
        this.name = name;
        this.id = id;
        this.state = state;
        this.downloadLink = downloadLink;
        this.downloadLinkError = downloadLinkError;
        this.downloadLinkErrorCount = downloadLinkErrorCount;
        this.resourceKey = resourceKey;
        this.resourcePath = resourcePath;
    }

    @Override
    public String toString() {
        return "DownloadLinkInfo{" +
                "name='" + name + '\'' +
                ", id='" + id + '\'' +
                ", downloadLink='" + downloadLink + '\'' +
                ", state=" + state +
                ", downloadLinkError='" + downloadLinkError + '\'' +
                ", downloadLinkErrorCount=" + downloadLinkErrorCount +
                ", resourceKey='" + resourceKey + '\'' +
                ", resourcePath='" + resourcePath + '\'' +
                '}';
    }
}
