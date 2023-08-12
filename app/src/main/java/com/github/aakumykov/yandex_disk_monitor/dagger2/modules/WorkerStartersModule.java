package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;

import dagger.Module;
import dagger.Provides;

@Module
public class WorkerStartersModule {

    @Provides
    PreviewDownloadStarter providePreviewDownloadStarter(WorkManager workManager) {
        return new PreviewDownloadStarter(workManager);
    }

    @Provides
    DownloadLinkLoadingStarter provideDownloadLinkLoadingStarter(WorkManager workManager) {
        return new DownloadLinkLoadingStarter(workManager);
    }

    @Provides
    ImageDownloadingStarter provideImageDownloadingStarter(WorkManager workManager) {
        return new ImageDownloadingStarter(workManager);
    }

    @Provides
    SoundCheckerStarter provideSoundCheckerStarter(WorkManager workManager) {
        return new SoundCheckerStarter(workManager);
    }

    @Provides
    SoundDownloadingStarter provideSoundDownloadingStarter(WorkManager workManager) {
        return new SoundDownloadingStarter(workManager);
    }

    @Provides
    SoundUploadingStarter provideSoundUploaderStarter(WorkManager workManager) {
        return new SoundUploadingStarter(workManager);
    }

    @Provides
    VideoDownloadingStarter provideVideoDownloadingStarter(WorkManager workManager,
                                                           CloudItemRepository cloudItemRepository) {
        return new VideoDownloadingStarter(workManager, cloudItemRepository);
    }
}
