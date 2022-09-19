package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.RxWorker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repositories.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.util.List;

import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

public class UpdateCheckWorkerRx extends RxWorker {

    private static final String TAG = UpdateCheckWorkerRx.class.getSimpleName();

    // TODO: внедрять эти зависимости
    private final CloudAdapter<Resource> mCloudAdapter;
    private final CloudItemRepository mCloudItemRepository;


    /**
     * @param appContext   The application {@link Context}
     * @param workerParams Parameters to setup the internal state of this worker
     */
    public UpdateCheckWorkerRx(@NonNull Context appContext, @NonNull WorkerParameters workerParams) {
        super(appContext, workerParams);

        mCloudAdapter = new YandexDiskCloudAdapter();
        mCloudItemRepository = new CloudItemRepository(App.getAppDatabase().getCloudItemsDAO());
    }

    @NonNull @Override
    public Single<Result> createWork() {

        int existingItemCount = mCloudItemRepository.getItemsCount();

        final String resourceKey = "https://disk.yandex.ru/d/nYrrXKyv9cGUfQ";
        final YandexDiskRequestParams requestParams = new YandexDiskRequestParams(resourceKey, null);

        return mCloudAdapter
                .getListFromOffset(requestParams, existingItemCount)
                .doOnError(e -> {
                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                })
                .flatMap(new Function<List<CloudItem>, SingleSource<? extends Result>>() {
                    @Override
                    public SingleSource<? extends Result> apply(List<CloudItem> cloudItemList) throws Exception {
                        return mCloudItemRepository
                                .addListCompletable(cloudItemList)
                                .toSingle(Result::success);
                    }
                });
    }
}
