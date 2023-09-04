package com.github.aakumykov.yandex_disk_monitor.model;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.github.aakumykov.yandex_disk_monitor.ItemType;
import com.github.aakumykov.yandex_disk_monitor.config.ErrorCountConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;

@Entity(tableName = "cloud_items")
public class CloudItem {
    // == Свойства, доступные из объекта Resource (Yandex Disk API) сразу.

    // Вычисляется на основе свойства "name" (т.е. из расширения файла) или на основе exif-данных
    // изображения.
    @NonNull
    @ColumnInfo(name = "item_type")
    public final ItemType itemType;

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

    @ColumnInfo(name = "preview_error_count")
    private int mPreviewErrorCount;


    @NonNull
    @ColumnInfo(name = "download_link_state")
    private OpState mDownloadLinkState;

    @Nullable
    @ColumnInfo(name = "download_link")
    private String mDownloadLink;

    @Nullable
    @ColumnInfo(name = "download_link_error")
    private String mDownloadLinkError;

    @ColumnInfo(name = "download_link_error_count")
    private int mDownloadLinkErrorCount;


    @NonNull
    @ColumnInfo(name = "image_state")
    private OpState mImageState;

    @Nullable
    @ColumnInfo(name = "image_file_path")
    private String mImageFilePath;

    @Nullable
    @ColumnInfo(name = "image_error")
    private String mImageError;

    @ColumnInfo(name = "image_error_count")
    private int mImageErrorCount;


    @NonNull
    @ColumnInfo(name = "sound_file_state")
    private SoundFileState mSoundFileState;

    @Nullable
    @ColumnInfo(name = "sound_file_error")
    private String mSoundFileError;

    @ColumnInfo(name = "sound_file_error_count")
    private int mSoundFileErrorCount;


    @NonNull
    @ColumnInfo(name = "video_file_state", defaultValue = OpState.IDLE_STRING)
    private OpState mVideoFileState;

    @Nullable
    @ColumnInfo(name = "video_file_error")
    private String mVideoFileError;

    @Nullable
    @ColumnInfo(name = "video_downloading_work_id")
    private String mVideoDownloadingWorkId;


    // Свойства, устанавливаемые отдельно (не все)
    @Nullable
    @ColumnInfo(name = "update_check_id")
    private String mUpdateCheckId;


    /* В конструкторе фигурирут не все поля из БД, а те, что получаются из класса Resource (Yandex Disk API). */
    public CloudItem(@NonNull ItemType itemType,
                     @NonNull String name,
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
        this.itemType = checkNotNull(itemType);
        this.name = checkNotNull(name);
        this.id = checkNotNull(id);
        this.isDir = isDir;
        this.resourceKey = checkNotNull(resourceKey);
        this.resourcePath = resourcePath;
        this.previewURL = previewURL;
        this.cTime = cTime;
        this.mTime = mTime;
        this.fetchTime = fetchTime;
        this.fileName = checkNotNull(fileName);

        mPreviewState = OpState.IDLE;
        mDownloadLinkState = OpState.IDLE;
        mImageState = OpState.IDLE;
        mSoundFileState = SoundFileState.UNKNOWN;
        mVideoFileState = OpState.IDLE;
    }

    /*@Override @NonNull
    public String toString() {
        return "CloudItem{" +
                "itemType=" + itemType +
                ", name='" + name + '\'' +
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
                ", mPreviewErrorCount=" + mPreviewErrorCount +
                ", mDownloadLinkState=" + mDownloadLinkState +
                ", mDownloadLink='" + mDownloadLink + '\'' +
                ", mDownloadLinkError='" + mDownloadLinkError + '\'' +
                ", mDownloadLinkErrorCount=" + mDownloadLinkErrorCount +
                ", mImageState=" + mImageState +
                ", mImageFilePath='" + mImageFilePath + '\'' +
                ", mImageError='" + mImageError + '\'' +
                ", mImageErrorCount=" + mImageErrorCount +
                ", mSoundFileState=" + mSoundFileState +
                ", mSoundFileError='" + mSoundFileError + '\'' +
                ", mSoundFileErrorCount=" + mSoundFileErrorCount +
                '}';
    }
*/

    /*@NonNull @Override
    public String toString() {
        return CloudItem.class.getSimpleName() + " { id: " + id + ", name: " + name + " }";
    }*/

    @Override @NonNull
    public String toString() {
        return "CloudItem{" +
                "itemType=" + itemType +
                ", name='" + name + '\'' +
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
                ", mPreviewErrorCount=" + mPreviewErrorCount +
                ", mDownloadLinkState=" + mDownloadLinkState +
                ", mDownloadLink='" + mDownloadLink + '\'' +
                ", mDownloadLinkError='" + mDownloadLinkError + '\'' +
                ", mDownloadLinkErrorCount=" + mDownloadLinkErrorCount +
                ", mImageState=" + mImageState +
                ", mImageFilePath='" + mImageFilePath + '\'' +
                ", mImageError='" + mImageError + '\'' +
                ", mImageErrorCount=" + mImageErrorCount +
                ", mSoundFileState=" + mSoundFileState +
                ", mSoundFileError='" + mSoundFileError + '\'' +
                ", mSoundFileErrorCount=" + mSoundFileErrorCount +
                ", mVideoFileState=" + mVideoFileState +
                ", mVideoFileError='" + mVideoFileError + '\'' +
                ", updateCheckId='" + mUpdateCheckId + '\'' +
                '}';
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

    public int getPreviewErrorCount() {
        return mPreviewErrorCount;
    }

    public void setPreviewErrorCount(int previewErrorCount) {
        mPreviewErrorCount = previewErrorCount;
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

    public int getDownloadLinkErrorCount() {
        return mDownloadLinkErrorCount;
    }

    public void setDownloadLinkErrorCount(int downloadLinkErrorCount) {
        mDownloadLinkErrorCount = downloadLinkErrorCount;
    }


    @NonNull
    public SoundFileState getSoundFileState() {
        return mSoundFileState;
    }

    public void setSoundFileState(@NonNull SoundFileState soundFileState) {
        mSoundFileState = soundFileState;
    }

    @Nullable
    public String getSoundFileError() {
        return mSoundFileError;
    }

    public void setSoundFileError(@Nullable String soundError) {
        mSoundFileError = soundError;
    }

    public int getSoundFileErrorCount() {
        return mSoundFileErrorCount;
    }

    public void setSoundFileErrorCount(int soundErrorCount) {
        mSoundFileErrorCount = soundErrorCount;
    }


    @NonNull
    public OpState getVideoFileState() {
        return mVideoFileState;
    }

    public void setVideoFileState(@NonNull OpState videoFileState) {
        mVideoFileState = videoFileState;
    }

    @Nullable
    public String getVideoFileError() {
        return mVideoFileError;
    }

    public void setVideoFileError(@Nullable String videoFileError) {
        mVideoFileError = videoFileError;
    }

    @Nullable
    public String getVideoDownloadingWorkId() {
        return mVideoDownloadingWorkId;
    }

    public void setVideoDownloadingWorkId(@Nullable String videoDownloadingWorkId) {
        mVideoDownloadingWorkId = videoDownloadingWorkId;
    }


    // Has-методы

    /**
     * Возвращает true только в случае, если Preview State == SUCCESS и
     * preview file path != null. То есть, если в момент проверки идёт загрузка эскиза,
     * результат будет "не имеет". Поэтому при использовании этого метода
     * нужно учитывать статус "занят". То же относится к другим has-методам.
     */
    public boolean hasPreview() {
        return OpState.isSuccess(mPreviewState) && null != mPreviewFilePath;
    }

    /**
     * Смотрите описание метода {@link #hasPreview()}
     */
    public boolean hasDownloadLink() {
        return OpState.isSuccess(mDownloadLinkState) && null != mDownloadLink;
    }

    /**
     * Смотрите описание метода {@link #hasPreview()}
     */
    public boolean hasImage() {
        return OpState.isSuccess(mImageState) && null != mImageFilePath;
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

    public int getImageErrorCount() {
        return mImageErrorCount;
    }

    public void setImageErrorCount(int imageErrorCount) {
        mImageErrorCount = imageErrorCount;
    }

    public final String infoForLog() {
        return CloudItem.class.getSimpleName() + " { id = "+id+", name = "+name+" }";
    }

    public boolean isVideo() {
        return ItemType.VIDEO.equals(itemType);
    }

    public boolean isImage() {
        return ItemType.IMAGE.equals(itemType);
    }

    public boolean isPanorama() {
        return ItemType.SPHERIC_IMAGE.equals(itemType);
    }


    @Nullable
    public String getUpdateCheckId() {
        return mUpdateCheckId;
    }

    public void setUpdateCheckId(@Nullable String updateCheckId) {
        mUpdateCheckId = updateCheckId;
    }

    public boolean isPreviewFailed() {
        return getPreviewErrorCount() >= ErrorCountConfig.PREVIEW_ERROR_LIMIT;
    }

    public boolean isImageFailed() {
        return getImageErrorCount() >= ErrorCountConfig.IMAGE_ERROR_LIMIT;
    }

    public boolean hasAudioComment() {
        /*return SoundFileState.EXISTS_BOTH.equals(mSoundFileState) ||
                SoundFileState.EXISTS_LOCALLY.equals(mSoundFileState) ||
                SoundFileState.EXISTS_REMOTELY.equals(mSoundFileState);*/
        switch (mSoundFileState) {
            case UNKNOWN:
            case NOT_EXISTS_LOCALLY:
            case NOT_EXISTS_REMOTELY:
                return false;
            default:
                return true;
        }
    }
}
