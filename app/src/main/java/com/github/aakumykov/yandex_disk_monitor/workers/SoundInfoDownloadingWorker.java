package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemSoundInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.yandex_disk_file_checker.YandexDiskFileChecker;

public class SoundInfoDownloadingWorker extends Worker {

    private final CloudItemRepository mCloudItemRepository;
    private final YandexDiskFileChecker mYandexDiskFileChecker;

    public SoundInfoDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mYandexDiskFileChecker = new YandexDiskFileChecker();
    }

    public static Data prepareInputData(CloudItemSoundInfo cloudItemSoundInfo) {
        return new Data.Builder()
                .putString(WorkerDataConfig.ITEM_ID, cloudItemSoundInfo.id)
                .putString(WorkerDataConfig.SOUND_FILE_NAME, cloudItemSoundInfo.getSoundFileName())
                .build();
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String itemId = inputData.getString(WorkerDataConfig.ITEM_ID);
        @Nullable final String soundFileName = inputData.getString(WorkerDataConfig.SOUND_FILE_NAME);

        checkNotNull(itemId);

        if (null == soundFileName) {
            mCloudItemRepository.markAsHasNoSound(itemId);
            return Result.success();
        }

        return Result.success();
    }
}
