package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.comment_player.SoundPlayerWrapper;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;

import dagger.Module;
import dagger.Provides;

@Module
public class CommentPlayerModule {

    @AppScope
    @Provides
    SoundPlayerWrapper provideSoundPlayerWrapper() {
        return new SoundPlayerWrapper();
    }

    // TODO: @ImageViewScope

    @AppScope
    @Provides
    CommentPlayer provideCommentPlayer(CloudItemRepository cloudItemRepository,
                                       SoundDownloadingStarter soundDownloadingStarter,
                                       SoundCheckerStarter soundCheckerStarter,
                                       SoundLocalDataSource2 soundLocalDataSource,
                                       SoundPlayerWrapper soundPlayerWrapper
   ) {
        return new CommentPlayer(cloudItemRepository,
                soundDownloadingStarter,
                soundCheckerStarter,
                soundLocalDataSource,
                soundPlayerWrapper);
    }
}
