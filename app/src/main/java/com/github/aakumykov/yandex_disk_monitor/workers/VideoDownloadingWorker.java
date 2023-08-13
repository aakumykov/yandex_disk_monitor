package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.WorkerParameters;

import com.github.aakumykov.okhttp_file_downloader.FileDownloader;
import com.github.aakumykov.okhttp_file_downloader.ProgressCallback;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.AppComponent;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.util.Timer;
import java.util.TimerTask;

public class VideoDownloadingWorker extends BasicWorker {

    private static final String TAG = VideoDownloadingWorker.class.getSimpleName();
    public static final String PROGRESS = "PROGRESS";
    public static final String LOADED_BYTES = "LOADED_BYTES";
    public static final String TOTAL_BYTES = "TOTAL_BYTES";

    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final VideoLocalDataSource mVideoLocalDataSource;
    private final FileDownloader mFileDownloader;
    private final Data.Builder mProgressDataBuilder;

    private boolean mIsCancelled = false; // Не слишком надёжно, но пока так.
    private long mLoadedBytes = 0L;
    private long mTotalBytes = 0L;
    private float mProgressPercent = 0f;
    @Nullable private Timer mTimer;


    public VideoDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        final AppComponent appComponent = App.getAppComponentStatic();

        mAppPreferences = appComponent.getAppPreferences();
        mCloudItemRepository = appComponent.getCloudItemRepository();
        mVideoLocalDataSource = appComponent.getVideoLocalDataSource();
        mFileDownloader = appComponent.getFileDownloader();

        mProgressDataBuilder = new Data.Builder();
    }

    // FIXME: проверить, будут ли перезапускаться задачи при исключениях и возврате ошибки

    @NonNull @Override
    public Result doWork() {

        final String itemId = getItemId();
        if (null == itemId)
            return failLogAndResult(null, "Item id is null");


        final String resourceKey = mAppPreferences.getResourceKey();
        if (null == resourceKey)
            return failLogAndResult(itemId, "resourceKey is null");


        final String downloadLink = mCloudItemRepository.getDownloadLink(itemId);
        if (null == downloadLink)
            return failLogAndResult(itemId, "Download link is null for item with id: '"+itemId+"'");


        final CloudItem cloudItem = mCloudItemRepository.getItemById(itemId);
        if (null == cloudItem)
            return failLogAndResult(itemId, "There is no CloudItem with id: '"+itemId+"'");

        try {
            mTimer = new Timer();
            mTimer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    setProgressAsync(progressData(mLoadedBytes, mTotalBytes, mProgressPercent));
                }
            }, 0, 1000L);

            mIsCancelled = false;

            mCloudItemRepository.markAsVideoDownloadingBusy(itemId);

            mFileDownloader.setProgressCallback(new ProgressCallback() {
                @Override
                public void onProgress(long bytes, long total, float percent) {
                    mLoadedBytes = bytes;
                    mTotalBytes = total;
                    mProgressPercent = percent;
                }

                @Override
                public void onComplete() {

                }
            });

            final File downloadedFile = mFileDownloader.download(downloadLink);

            mVideoLocalDataSource.putFile(downloadedFile, cloudItem);
            mCloudItemRepository.markAsVideoDownloadingSuccess(itemId);

            return successResult();
        }
        catch (Exception e) {
            if (mIsCancelled) {
                mCloudItemRepository.markAsVideoDownloadingIdle(itemId);
                return successResult();
            }
            else {
                final String errorMsg = ExceptionUtils.getErrorMessage(e);
                return failLogAndResult(getItemId(), errorMsg, e);
            }
        }
    }

    @Override
    public void onStopped() {
        super.onStopped();

        if (null != mTimer)
            mTimer.purge();

        mFileDownloader.stopDownloading();

        mIsCancelled = true;
    }

    @NonNull
    private Result failLogAndResult(@Nullable String itemId, String errorMsg) {
        return failLogAndResult(itemId, errorMsg, null);
    }

    @NonNull
    private Result failLogAndResult(@Nullable String itemId, String errorMsg, @Nullable Exception exception) {

        if (null != itemId)
            mCloudItemRepository.markAsVideoDownloadingError(itemId, errorMsg);

        if (null != exception) Log.e(TAG, errorMsg, exception);
        else Log.e(TAG, errorMsg);

        return Result.failure(WorkerDataHelper.error(errorMsg));
    }

    private Result successResult() {
        return Result.success();
    }

    private Data progressData(final long loadedBytes, final long totalBytes, final float percent) {
        return mProgressDataBuilder
                .putFloat(PROGRESS, percent)
                .putLong(LOADED_BYTES, loadedBytes)
                .putLong(TOTAL_BYTES, totalBytes)
                .build();
    }
}
