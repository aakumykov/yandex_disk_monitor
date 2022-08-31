package com.github.aakumykov.yandex_disk_monitor.model;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cloud_items")
public class CloudItem {

    @PrimaryKey @NonNull
    public final String name;

    @Nullable
    @ColumnInfo(name = "file_name")
    public String fileName;

    @NonNull
    public State state;

    @Nullable
    @ColumnInfo(name = "session_id")
    public String sessionId;

    @NonNull
    @ColumnInfo(name = "resource_key")
    public final String resourceKey;

    @Nullable
    public final String path;

    @Nullable
    @ColumnInfo(name = "download_url")
    public final String downloadURL;

    @Nullable
    @ColumnInfo(name = "preview_url")
    public final String previewURL;

    @Nullable
    @ColumnInfo(name = "preview_file_path")
    public final String previewFilePath;

    @Nullable
    @ColumnInfo(name = "local_file_path")
    public final String localFilePath;

    @ColumnInfo(name = "c_time")
    public final long cTime;

    @ColumnInfo(name = "m_time")
    public final long mTime;

    @ColumnInfo(name = "id_dir")
    public final boolean isDir;

    @ColumnInfo(name = "error_message")
    public final String errorMessage;


    public CloudItem(@NonNull String name,
                     @Nullable String fileName,
                     @NonNull State state,
                     @Nullable String sessionId,
                     @NonNull String resourceKey,
                     @Nullable String path,
                     boolean isDir,
                     @Nullable String downloadURL,
                     @Nullable String previewURL,
                     @Nullable String previewFilePath,
                     @Nullable String localFilePath,
                     long cTime,
                     long mTime,
                     @Nullable String errorMessage
    ) {
        this.name = name;
        this.fileName = fileName;
        this.state = state;
        this.sessionId = sessionId;
        this.resourceKey = resourceKey;
        this.path = path;
        this.isDir = isDir;
        this.downloadURL = downloadURL;
        this.previewURL = previewURL;
        this.previewFilePath = previewFilePath;
        this.localFilePath = localFilePath;
        this.cTime = cTime;
        this.mTime = mTime;
        this.errorMessage = errorMessage;
    }


    public boolean isProcessingNow(@NonNull String sessionId) {
        checkNotNull(sessionId);
        return State.PROCESSING.equals(this.state) && sessionId.equals(this.sessionId);
    }

    public boolean hasDownloadURL() {
        return null != this.downloadURL;
    }

    public boolean hasError() {
        return State.ERROR.equals(this.state);
    }

    @Override
    public String toString() {
        return "CloudItem{" +
                "name='" + name + '\'' +
                ", state=" + state +
                ", sessionId='" + sessionId + '\'' +
                ", resourceKey='" + resourceKey + '\'' +
                ", path='" + path + '\'' +
                ", downloadURL='" + downloadURL + '\'' +
                ", previewURL='" + previewURL + '\'' +
                ", previewFilePath='" + previewFilePath + '\'' +
                ", localFilePath='" + localFilePath + '\'' +
                ", cTime=" + cTime +
                ", mTime=" + mTime +
                ", isDir=" + isDir +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }

    public boolean hasLocalFile() {
        return null != localFilePath;
    }

    public boolean hasPreview() {
        return null != previewFilePath;
    }


    @Nullable
    public String getFileName() {
        return fileName;
    }

    public void setFileName(@Nullable String fileName) {
        this.fileName = fileName;
    }

    public boolean isFile() {
        return !isDir;
    }


    public enum State {
        INITIAL,
        PROCESSING,
        HAS_URL,
        HAS_PREVIEW,
        HAS_LOCAL_IMAGE,
        ERROR
    }
}
