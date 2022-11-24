package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.data_sources.RemoteSoundDataSource;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;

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
    SoundDownloadingStarter provideSoundDownloadingStarter(WorkManager workManager, RemoteSoundDataSource remoteSoundDataSource) {
        return new SoundDownloadingStarter(workManager, remoteSoundDataSource);
    }

    @Provides
    SoundUploadingStarter provideSoundUploaderStarter(WorkManager workManager) {
        return new SoundUploadingStarter(workManager);
    }
}
