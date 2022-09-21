package com.github.aakumykov.yandex_disk_monitor.workers.check_for_upgates;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.RxWorker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model_helpers.CloudItemGsonHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.util.List;

import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

public class GetNewItemsWorker extends RxWorker {

    public static final String TAG = GetNewItemsWorker.class.getSimpleName();

    // TODO: внедрять эти зависимости
    private final CloudAdapter<Resource> mCloudAdapter;
    private final CloudItemGsonHelper mCloudItemGsonHelper;


    public GetNewItemsWorker(@NonNull Context appContext, @NonNull WorkerParameters workerParams) {
        super(appContext, workerParams);

        mCloudAdapter = new YandexDiskCloudAdapter();
        mCloudItemGsonHelper = new CloudItemGsonHelper();
    }

    @NonNull @Override
    public Single<Result> createWork() {

//        setProgressAsync(makeOpStateData(OpState.IDLE));

        final int existingItemsCount = getInputData().getInt(Constants.KEY_EXISTING_ITEMS_COUNT, 0);

        if (0 == existingItemsCount) {
            final String errorMsg = "В репозитории отсутствуют элементы, не могу проверять обновления";
            Log.e(TAG, errorMsg);
            throw new RuntimeException(errorMsg);
        }


        final String resourceKey = "https://disk.yandex.ru/d/nYrrXKyv9cGUfQ";
        final YandexDiskRequestParams requestParams = new YandexDiskRequestParams(resourceKey, null);

        return mCloudAdapter
                .getListFromOffset(requestParams, existingItemsCount)
                .doOnSubscribe(d -> {
                    setProgressAsync(makeOpStateData(OpState.BUSY));
                })
                .doOnError(e -> {
                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    setProgressAsync(makeOpStateData(OpState.ERROR));
                })
                .doOnSuccess(list -> {
                    setProgressAsync(makeOpStateData(OpState.SUCCESS));
                })
                .flatMap(new Function<List<CloudItem>, SingleSource<? extends Result>>() {
                    @Override
                    public SingleSource<? extends Result> apply(List<CloudItem> cloudItemList) throws Exception {

                        final String[] cloudItemsAsJSON = new String[cloudItemList.size()];

                        for (int i = 0; i < cloudItemList.size(); i++)
                            cloudItemsAsJSON[i] = mCloudItemGsonHelper.toJson(cloudItemList.get(i));

                        final Data data = new Data.Builder()
                                .putStringArray(Constants.KEY_ITEM_LIST, cloudItemsAsJSON)
                                .build();

                        return Single.just(Result.success(data));
                    }
                });
    }

    private Data makeOpStateData(OpState opState) {
        return new Data.Builder()
                .putString(Constants.KEY_OPERATION_STATE, opState.name())
                .build();
    }
}
