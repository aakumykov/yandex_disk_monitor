package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.config.ConcurrencyConfig;
import com.github.aakumykov.yandex_disk_monitor.download_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemPreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;

import java.util.List;

public class ItemComponentsDownloadingWorker extends Worker {

    private final CloudItemRepository mCloudItemRepository;
    private final PreviewDownloadStarter mPreviewDownloadStarter;
//    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
//    private final ImageDownloadingStarter mImageDownloadingStarter;

    public ItemComponentsDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        mCloudItemRepository = CloudItemRepository.getInstance(context);

        final WorkManager workManager = WorkManager.getInstance(context);

        mPreviewDownloadStarter = new PreviewDownloadStarter(workManager);
//        mDownloadLinkLoadingStarter = new DownloadLinkLoadingStarter(workManager);
//        mImageDownloadingStarter = new ImageDownloadingStarter(workManager);
    }

    @NonNull @Override
    public Result doWork() {

        List<CloudItemPreviewInfo> previewNeededList = getItemsWithoutPreview();

        while (previewNeededList.size() > 0) {
            if (isStopped())
                return Result.failure(WorkerDataHelper.error("Worker был остановлен."));

            for (CloudItemPreviewInfo cloudItemPreviewInfo : previewNeededList)
                mPreviewDownloadStarter.loadPreviewFor(cloudItemPreviewInfo);

            previewNeededList = getItemsWithoutPreview();
        }

        return Result.success();
    }

    private List<CloudItemPreviewInfo> getItemsWithoutPreview() {
        return mCloudItemRepository.getItemsWithoutPreview(ConcurrencyConfig.PREVIEW_DOWNLOADING_PARALLELISM);
    }
}
