package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.RxWorker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.repositories.CloudItemRepository;

import io.reactivex.Single;
import io.reactivex.functions.Function;

public class GetItemsCountWorker extends RxWorker {

    public static final String KEY_ITEMS_COUNT = "ITEMS_COUNT";
    public static final String TAG = GetItemsCountWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;

    public GetItemsCountWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mCloudItemRepository = new CloudItemRepository(App.getAppDatabase().getCloudItemsDAO());
    }

    @NonNull @Override
    public Single<Result> createWork() {
        return mCloudItemRepository.getItemsCountSingle()
                .map(new Function<Integer, Result>() {
                    @Override
                    public Result apply(Integer integer) throws Exception {
                        Data data = new Data.Builder()
                                .putInt(KEY_ITEMS_COUNT, integer)
                                .build();
                        return Result.success(data);
                    }
                });
    }
}
