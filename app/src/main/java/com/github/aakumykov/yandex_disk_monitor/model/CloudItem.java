package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

@Entity(tableName = "cloud_items")
public class CloudItem {

    // Свойства, доступные из объекта Resource (Yandex Disk API) сразу.
    @PrimaryKey @NonNull
    public final String name;

    @NonNull
    public final String id;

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

    @ColumnInfo(name = "fetch_time")
    public final long fetchTime;

    @ColumnInfo(name = "is_dir")
    public final boolean isDir;

    /**
     * Генерируется как MD5-хеш комбинации свойств name и mTime.
     */
    @NonNull
    @ColumnInfo(name = "file_name")
    public String fileName;


    // Свойства, получаемые позже (асинхронно).
    @NonNull
    @ColumnInfo(name = "preview_state")
    private OpState mPreviewState;

    @Nullable
    @ColumnInfo(name = "preview_file_path")
    private String mPreviewFilePath;

    @Nullable
    @ColumnInfo(name = "preview_error")
    private String mPreviewError;


    @NonNull
    @ColumnInfo(name = "download_link_state")
    private OpState mDownloadLinkState;

    @Nullable
    @ColumnInfo(name = "download_link")
    private String mDownloadLink;

    @Nullable
    @ColumnInfo(name = "download_link_error")
    private String mDownloadLinkError;


    @NonNull
    @ColumnInfo(name = "image_state")
    private OpState mImageState;

    @Nullable
    @ColumnInfo(name = "image_file_path")
    private String mImageFilePath;

    @Nullable
    @ColumnInfo(name = "image_error")
    private String mImageError;


    @Nullable
    @ColumnInfo(name = "sound_file_name")
    private String mSoundFileName;

    @NonNull
    @ColumnInfo(name = "sound_uploading_state")
    private OpState mSoundUploadingState;

    @Nullable
    @ColumnInfo(name = "sound_uploading_error")
    private String mSoundUploadingError;

    @NonNull
    @ColumnInfo(name = "sound_downloading_state")
    private OpState mSoundDownloadingState;

    @Nullable
    @ColumnInfo(name = "sound_downloading_error")
    private String mSoundDownloadingError;


    public CloudItem(@NonNull String name,
                     @NonNull String id,
                     boolean isDir,
                     @NonNull String resourceKey,
                     @Nullable String resourcePath,
                     @Nullable String previewURL,
                     long cTime,
                     long mTime,
                     long fetchTime,
                     @NonNull String fileName
    ) {
        this.name = name;
        this.id = id;
        this.isDir = isDir;
        this.resourceKey = resourceKey;
        this.resourcePath = resourcePath;
        this.previewURL = previewURL;
        this.cTime = cTime;
        this.mTime = mTime;
        this.fetchTime = fetchTime;
        this.fileName = fileName;

        mPreviewState = OpState.IDLE;
        mDownloadLinkState = OpState.IDLE;
        mImageState = OpState.IDLE;
        mSoundUploadingState = OpState.IDLE;
        mSoundDownloadingState = OpState.IDLE;
    }

    @Override
    public String toString() {
        return "CloudItem{" +
                "name='" + name + '\'' +
                ", id='" + id + '\'' +
                ", resourceKey='" + resourceKey + '\'' +
                ", resourcePath='" + resourcePath + '\'' +
                ", previewURL='" + previewURL + '\'' +
                ", cTime=" + cTime +
                ", mTime=" + mTime +
                ", fetchTime=" + fetchTime +
                ", isDir=" + isDir +
                ", fileName='" + fileName + '\'' +
                ", mPreviewState=" + mPreviewState +
                ", mPreviewFilePath='" + mPreviewFilePath + '\'' +
                ", mPreviewError='" + mPreviewError + '\'' +
                ", mDownloadLinkState=" + mDownloadLinkState +
                ", mDownloadLink='" + mDownloadLink + '\'' +
                ", mDownloadLinkError='" + mDownloadLinkError + '\'' +
                ", mImageState=" + mImageState +
                ", mImageFilePath='" + mImageFilePath + '\'' +
                ", mImageError='" + mImageError + '\'' +
                '}';
    }

    public boolean hasPreview() {
        return null != mPreviewFilePath;
    }

    public void setPreviewFilePath(@Nullable String path) {
        mPreviewFilePath = path;
    }

    @Nullable
    public String getPreviewFilePath() {
        return mPreviewFilePath;
    }

    @NonNull
    public OpState getPreviewState() {
        return mPreviewState;
    }

    public synchronized void setPreviewState(@NonNull OpState previewState) {
        mPreviewState = previewState;
    }

    @Nullable
    public String getPreviewError() {
        return mPreviewError;
    }

    public void setPreviewError(@Nullable String previewError) {
        mPreviewError = previewError;
    }


    public boolean hasDownloadLink() {
        return null != mDownloadLink;
    }

    @NonNull
    public OpState getDownloadLinkState() {
        return mDownloadLinkState;
    }

    public void setDownloadLinkState(@NonNull OpState opState) {
        mDownloadLinkState = opState;
    }

    @Nullable
    public String getDownloadLink() {
        return mDownloadLink;
    }

    public void setDownloadLink(@Nullable String downloadLink) {
        mDownloadLink = downloadLink;
    }

    @Nullable
    public String getDownloadLinkError() {
        return mDownloadLinkError;
    }

    public void setDownloadLinkError(@Nullable String downloadLinkError) {
        mDownloadLinkError = downloadLinkError;
    }


    @Nullable
    public String getSoundFileName() {
        return mSoundFileName;
    }

    public void setSoundFileName(@NonNull String soundFileName) {
        mSoundFileName = soundFileName;
    }


    public OpState getSoundUploadingState() {
        return mSoundUploadingState;
    }

    public void setSoundUploadingState(@NonNull OpState soundState) {
        mSoundUploadingState = soundState;
    }

    @Nullable
    public String getSoundUploadingError() {
        return mSoundUploadingError;
    }

    public void setSoundUploadingError(@NonNull String errorMsg) {
        mSoundUploadingError = errorMsg;
    }


    @NonNull
    public OpState getSoundDownloadingState() {
        return mSoundDownloadingState;
    }

    public void setSoundDownloadingState(@NonNull OpState soundDownloadingState) {
        mSoundDownloadingState = soundDownloadingState;
    }

    @Nullable
    public String getSoundDownloadingError() {
        return mSoundDownloadingError;
    }

    public void setSoundDownloadingError(@Nullable String soundDownloadingError) {
        mSoundDownloadingError = soundDownloadingError;
    }


    // Для корректной работы метода нужно стирать поле imageFilePath при ошибке его загрузки.
    public boolean hasImage() {
        return null != mImageFilePath;
    }

    @NonNull
    public OpState getImageState() {
        return mImageState;
    }

    public void setImageState(@NonNull OpState imageState) {
        mImageState = imageState;
    }

    @Nullable
    public String getImageFilePath() {
        return mImageFilePath;
    }

    public void setImageFilePath(@Nullable String imageFilePath) {
        mImageFilePath = imageFilePath;
    }

    @Nullable
    public String getImageError() {
        return mImageError;
    }

    public void setImageError(@Nullable String imageError) {
        mImageError = imageError;
    }


}
