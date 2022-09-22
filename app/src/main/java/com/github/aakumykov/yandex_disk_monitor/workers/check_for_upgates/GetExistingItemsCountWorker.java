package com.github.aakumykov.yandex_disk_monitor.workers.check_for_upgates;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.RxWorker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;

import io.reactivex.Single;
import io.reactivex.functions.Function;

public class GetExistingItemsCountWorker extends RxWorker {

    public static final String KEY_EXISTING_ITEMS_COUNT = "EXISTING_ITEMS_COUNT";
    public static final String TAG = GetExistingItemsCountWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;

    public GetExistingItemsCountWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mCloudItemRepository = new CloudItemRepository(App.getAppDatabase().getCloudItemsDAO());
    }

    @NonNull @Override
    public Single<Result> createWork() {
        return mCloudItemRepository.getExistingItemsCountSingle()
                .map(new Function<Integer, Result>() {
                    @Override
                    public Result apply(Integer integer) throws Exception {
                        Data data = new Data.Builder()
                                .putInt(KEY_EXISTING_ITEMS_COUNT, integer)
                                .build();
                        return Result.success(data);
                    }
                });
    }
}
