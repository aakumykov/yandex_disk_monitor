package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.yandex_disk_utils.share_info_fetcher.YandexDiskShareInfoFetcher;

public class YandexShareInfoWorker extends BasicWorker {

    private static final String TAG = YandexShareInfoWorker.class.getSimpleName();
    public static final String ERROR_MSG = "ERROR_MSG";
    public static final String SHARE_NAME = "SHARE_NAME";
    private final AppPreferences mAppPreferences;

    public YandexShareInfoWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mAppPreferences = App.getAppComponentStatic().getAppPreferences();
    }

    @NonNull @Override
    public Result doWork() {
        try {
            final String resourceKey = mAppPreferences.getResourceKey();
            if (null == resourceKey)
                throw new IllegalStateException("Yandex Disk resource key is null");

            YandexDiskShareInfoFetcher yandexDiskShareInfoFetcher = new YandexDiskShareInfoFetcher();
            final String shareName = yandexDiskShareInfoFetcher.getShareName(resourceKey);

            mAppPreferences.setShareName(shareName);

            return Result.success(stringData(SHARE_NAME, shareName));
        }
        catch (Exception e) {
            String errorMsg = ExceptionUtils.getErrorMessage(e);
            Log.e(TAG, errorMsg);
            return Result.failure(stringData(ERROR_MSG, errorMsg));
        }
    }
}
