package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.services.VideoDownloader;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class VideoDownloadingWorker extends BasicWorker {

    private static final String TAG = VideoDownloadingWorker.class.getSimpleName();

    public static final String PROGRESS = "PROGRESS";
    public static final String LOADED_BYTES = "LOADED_BYTES";
    public static final String TOTAL_BYTES = "TOTAL_BYTES";

    private final VideoDownloader mVideoDownloader;
    private final Data.Builder mProgressDataBuilder;


    public VideoDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mVideoDownloader = App.getAppComponentStatic().getVideoDownloader();
        mProgressDataBuilder = new Data.Builder();
    }

    // FIXME: проверить, будут ли перезапускаться задачи при исключениях и возврате ошибки

    @NonNull @Override
    public Result doWork() {

        final String itemId = getItemId();
        if (null == itemId)
            return failLogAndResult(null, "Item id is null");

        try {
            mVideoDownloader.startLoadingVideo(itemId);
            return Result.success();
        }
        catch (Exception e) {
            return failLogAndResult(itemId, e);
        }
    }

    @Override
    public void onStopped() {
        super.onStopped();
        mVideoDownloader.stopLoadingVideo();
    }

    @NonNull
    private Result failLogAndResult(@Nullable String itemId, String errorMsg) {
        return failLogAndResult(itemId, new Exception(errorMsg));
    }

    @NonNull
    private Result failLogAndResult(@Nullable String itemId, @Nullable Exception exception) {

        final String errorMsg = ExceptionUtils.getErrorMessage(exception);

        if (null != exception) Log.e(TAG, errorMsg, exception);
        else Log.e(TAG, errorMsg);

        return Result.failure(WorkerDataHelper.error(errorMsg));
    }

    private Data progressData(final long loadedBytes, final long totalBytes, final float percent) {
        return mProgressDataBuilder
                .putFloat(PROGRESS, percent)
                .putLong(LOADED_BYTES, loadedBytes)
                .putLong(TOTAL_BYTES, totalBytes)
                .build();
    }
}
