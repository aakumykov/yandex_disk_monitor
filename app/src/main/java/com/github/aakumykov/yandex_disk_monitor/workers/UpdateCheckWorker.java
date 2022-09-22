package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.RxWorker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.UpdatesChecker;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

public class UpdateCheckWorker extends RxWorker {

    // TODO: внедрять зависимости

    private static final String KEY_WORK_STATE = "WORK_STATE";
    private static final String TAG = UpdateCheckWorker.class.getSimpleName();
    private final UpdatesChecker mUpdatesChecker;

    public UpdateCheckWorker(@NonNull Context appContext, @NonNull WorkerParameters workerParams) {
        super(appContext, workerParams);

        CloudItemRepository cloudItemRepository = CloudItemRepository.getInstance();
        YandexDiskCloudAdapter yandexDiskCloudAdapter = new YandexDiskCloudAdapter();
        mUpdatesChecker = new UpdatesChecker(cloudItemRepository, yandexDiskCloudAdapter);

        setProgressAsync(progressData(WorkState.IDLE));
    }

    @NonNull @Override
    public Single<Result> createWork() {

        Log.d(TAG, "createWork()");

        return mUpdatesChecker.fetchNewPhoto()
                .doOnSubscribe(d -> {
                    setProgressAsync(progressData(WorkState.BUSY));
                })
                .doOnSuccess(arg -> {
                    setProgressAsync(progressData(WorkState.SUCCESS));
                })
                .doOnError(e -> {
                    setProgressAsync(progressData(WorkState.ERROR));
                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                })
                .flatMap(new Function<Integer, SingleSource<? extends Result>>() {
                    @Override
                    public SingleSource<? extends Result> apply(Integer integer) throws Exception {
                        final Data outputData = new Data.Builder()
                                .putInt(UpdatesChecker.KEY_NEW_ITEMS_COUNT, integer)
                                .build();
                        return Single.just(Result.success(outputData));
                    }
                });

    }

    private Data progressData(@NonNull WorkState workState) {
        return new Data.Builder().putString(KEY_WORK_STATE, workState.name()).build();
    }

    public enum WorkState {
        IDLE,
        BUSY,
        SUCCESS,
        ERROR
    }
}
