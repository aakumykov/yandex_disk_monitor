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

    @NonNull
    @ColumnInfo(name = "download_link_state")
    public final OpState state;

    @Nullable
    @ColumnInfo(name = "download_link")
    public final String link;

    @Nullable
    @ColumnInfo(name = "download_link_error")
    public final String linkError;

//    @ColumnInfo(name = "download_link_error_count")
//    private final int linkErrorCount;

    @NonNull
    @ColumnInfo(name = "resource_key")
    public final String resourceKey;

    @Nullable
    @ColumnInfo(name = "resource_path")
    public final String resourcePath;


    public DownloadLinkInfo(@NonNull String name,
                            @NonNull String id,
                            @NonNull OpState state,
                            @Nullable String link,
                            @Nullable String linkError,
//                            int linkErrorCount,
                            @NonNull String resourceKey,
                            @Nullable String resourcePath
    ) {
        this.name = name;
        this.id = id;
        this.state = state;
        this.link = link;
        this.linkError = linkError;
//        this.linkErrorCount = linkErrorCount;
        this.resourceKey = resourceKey;
        this.resourcePath = resourcePath;
    }

    @Override
    public String toString() {
        return "DownloadLinkInfo{" +
                "name='" + name + '\'' +
                ", id='" + id + '\'' +
                ", state=" + state +
                ", link='" + link + '\'' +
                ", linkError='" + linkError + '\'' +
//                ", linkErrorCount=" + linkErrorCount +
                ", resourceKey='" + resourceKey + '\'' +
                ", resourcePath='" + resourcePath + '\'' +
                '}';
    }
}
