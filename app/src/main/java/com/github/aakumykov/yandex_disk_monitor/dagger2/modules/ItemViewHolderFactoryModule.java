package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;

import dagger.Module;
import dagger.Provides;

@Module
public class ItemViewHolderFactoryModule {

    @AppScope
    @Provides
    ItemViewHolderFactory provideItemViewHolderFactory(Context context,
                                                       DualPageExoPlayer dualPageExoPlayer,
                                                       ImageDownloadingStarter imageDownloadingStarter) {
        return new ItemViewHolderFactory(
                context,
                dualPageExoPlayer,
                imageDownloadingStarter);
    }
}
