package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.item_types.ItemType;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.SphericalImageDetector;

import java.io.File;

public class SphericImageDetectingWorker extends Worker {

    private static final String TAG = SphericImageDetectingWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;

    public SphericImageDetectingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mCloudItemRepository = CloudItemRepository.getInstance(context);
    }

    @NonNull @Override
    public Result doWork() {
        final Data inputData = getInputData();
        final String itemName = inputData.getString(ImageDownloadingWorker.KEY_ITEM_NAME);

        if (TextUtils.isEmpty(itemName)) {
            Log.e(TAG, "Item name is empty or null");
            return Result.failure();
        }

        final CloudItem cloudItem = mCloudItemRepository.getItemByName(itemName);
        final String imageFilePath = cloudItem.getImageFilePath();

        if (null == imageFilePath) {
            Log.e(TAG, "Image file path from CloudItem with name '"+itemName+"' is null");
            return Result.failure();
        }

        if (SphericalImageDetector.isSphericalImage(new File(imageFilePath)))
            mCloudItemRepository.changeItemType(cloudItem.id, ItemType.SPHERIC_IMAGE);

        return Result.success();
    }
}
