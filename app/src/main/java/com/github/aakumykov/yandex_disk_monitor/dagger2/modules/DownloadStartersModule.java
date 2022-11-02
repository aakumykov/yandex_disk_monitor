package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.download_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_starters.PreviewDownloadStarter;

import dagger.Module;
import dagger.Provides;

@Module
public class DownloadStartersModule {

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
}
