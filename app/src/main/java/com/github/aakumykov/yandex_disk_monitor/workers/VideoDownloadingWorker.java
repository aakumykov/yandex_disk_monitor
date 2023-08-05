package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.WorkerParameters;

import com.github.aakumykov.okhttp_file_downloader.OkHttpFileDownloader;
import com.github.aakumykov.okhttp_file_downloader.exceptions.BadResponseException;
import com.github.aakumykov.okhttp_file_downloader.exceptions.EmptyBodyException;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.AppComponent;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.io.IOException;

public class VideoDownloadingWorker extends BasicWorker {

    private static final String TAG = VideoDownloadingWorker.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final VideoLocalDataSource mVideoLocalDataSource;

    public VideoDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        final AppComponent appComponent = App.getAppComponentStatic();
        mAppPreferences = appComponent.getAppPreferences();
        mCloudItemRepository = appComponent.getCloudItemRepository();
        mVideoLocalDataSource = appComponent.getVideoLocalDataSource();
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
            // FIXME: скачивать в контролируемое место.
            final File loadedFile = new File(itemId);

            final OkHttpFileDownloader okHttpFileDownloader = OkHttpFileDownloader.create(loadedFile);

            mCloudItemRepository.markAsVideoDownloadingBusy(itemId);
            okHttpFileDownloader.download(downloadLink);
            mVideoLocalDataSource.putFile(loadedFile, cloudItem);
            mCloudItemRepository.markAsVideoDownloadingSuccess(itemId);

            return Result.success();
        }
        catch (IOException | BadResponseException | EmptyBodyException e) {
            final String errorMsg = ExceptionUtils.getErrorMessage(e);
            return failLogAndResult(getItemId(), errorMsg, e);
        }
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
}
