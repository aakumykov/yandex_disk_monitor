package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cloud_items")
public class CloudItem {

    // Свойства, доступные из объекта Resource (Yandex Disk API) сразу.
    @PrimaryKey @NonNull
    public final String name;

    @NonNull
    @ColumnInfo(name = "resource_key")
    public final String resourceKey;

    @Nullable
    @ColumnInfo(name = "resource_path")
    public final String resourcePath;

    @Nullable
    @ColumnInfo(name = "preview_url")
    public final String previewURL;

    @ColumnInfo(name = "c_time")
    public final long cTime;

    @ColumnInfo(name = "m_time")
    public final long mTime;

    @ColumnInfo(name = "id_dir")
    public final boolean isDir;

    /**
     * Генерируется как MD5-хеш комбинации свойств name и mTime.
     */
    @Nullable
    @ColumnInfo(name = "file_name")
    public String fileName;


    // Свойства, получаемые позже (асинхронно).
    @Nullable
    @ColumnInfo(name = "preview_file_path")
    private String mPreviewFilePath;


    /*@Nullable
    @ColumnInfo(name = "download_url")
    public final String downloadURL;

    @Nullable
    @ColumnInfo(name = "download_url_error")
    public final String downloadURLError;


    @Nullable
    @ColumnInfo(name = "preview_file_path")
    public final String previewFilePath;

    @Nullable
    @ColumnInfo(name = "preview_error")
    public final String previewError;


    @Nullable
    @ColumnInfo(name = "local_file_path")
    public final String localFilePath;*/



    public CloudItem(@NonNull String name,
                     boolean isDir,
                     @NonNull String resourceKey,
                     @Nullable String resourcePath,
                     @Nullable String previewURL,
                     long cTime,
                     long mTime,
                     @NonNull String fileName
    ) {
        this.name = name;
        this.isDir = isDir;
        this.resourceKey = resourceKey;
        this.resourcePath = resourcePath;
        this.previewURL = previewURL;
        this.cTime = cTime;
        this.mTime = mTime;
        this.fileName = fileName;
    }

    public boolean hasPreview() {
        return null != mPreviewFilePath;
    }

    public void setPreviewFilePath(String path) {
        mPreviewFilePath = path;
    }

    public String getPreviewFilePath() {
        return mPreviewFilePath;
    }
}
