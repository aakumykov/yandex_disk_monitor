package com.github.aakumykov.yandex_disk_monitor.workers.check_for_upgates;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.RxWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model_helpers.CloudItemGsonHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import io.reactivex.Single;

public class SaveItemsWorker extends RxWorker {

    public static final String TAG = SaveItemsWorker.class.getSimpleName();
    // TODO: внедрять
    private final CloudItemRepository mCloudItemRepository;
    private final CloudItemGsonHelper mCloudItemGsonHelper;

    public SaveItemsWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mCloudItemRepository = new CloudItemRepository(App.getAppDatabase().getCloudItemsDAO());
        mCloudItemGsonHelper = new CloudItemGsonHelper();
    }

    @NonNull @Override
    public Single<Result> createWork() {

        final String[] stringArray = getInputData().getStringArray(Constants.KEY_ITEM_LIST);

        final List<CloudItem> cloudItemList = Stream.of(stringArray)
                .map(mCloudItemGsonHelper::fromJSON)
                .collect(Collectors.toList());

        return mCloudItemRepository.addListCompletable(cloudItemList)
                .toSingleDefault(Result.success());
    }
}
