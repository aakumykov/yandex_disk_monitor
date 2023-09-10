package com.github.aakumykov.yandex_disk_monitor.dagger2;

import androidx.lifecycle.LifecycleOwner;

import com.github.aakumykov.okhttp_file_downloader.FileDownloader;
import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.ItemEventsDispatcher;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.ObservableAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.CommentPlayerNew;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.CommentPlayerNewAssistedFactory;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.CommentPlayerStopController;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.PlayerGUI;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.PlayerView;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.AppModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.CloudAdaptersModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.CustomExoPlayerModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.DAOModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.DataSourcesModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.DirsModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.EventBusModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.ExoPlayerModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.FileDownloaderModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.FileNameGeneratorsModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.FileSystemModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.InputEventsDispatcherModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.RepositoryModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.SoundRecorderModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.UpdatesFetcherModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.ViewModelsModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.WorkManagerModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.WorkerStartersModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.YandexDiskModule;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.SoundLocalFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment.PlayerGUIAssistedFactory;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.github.aakumykov.yandex_disk_monitor.view_models.NewItemsCloudFetcherFactory;
import com.github.aakumykov.yandex_disk_monitor.view_models.ViewModelsFactory;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;

import org.greenrobot.eventbus.EventBus;

import dagger.Component;

// FIXME: все объекты вряд ли должны быть Singleton-ами уровня приложения
@AppScope
@Component(
        modules = {
        AppModule.class,
        CloudAdaptersModule.class,
        WorkerStartersModule.class,
        RepositoryModule.class,
        ViewModelsModule.class,
        WorkManagerModule.class,
        UpdatesFetcherModule.class,
        DAOModule.class,
        DataSourcesModule.class,
        YandexDiskModule.class,
        SoundRecorderModule.class,
        CustomExoPlayerModule.class,
        EventBusModule.class,
        InputEventsDispatcherModule.class,
        DirsModule.class,
        FileNameGeneratorsModule.class,
        ExoPlayerModule.class,
        FileDownloaderModule.class,
        FileSystemModule.class
})
public abstract class AppComponent {

    public abstract ViewModelsFactory getViewModelsFactory();
    public abstract AppPreferences getAppPreferences();
    public abstract ObservableAppPreferences getObservableAppPreferences();
    public abstract SoundLocalDataSource getSoundLocalDataSource();
    public abstract SoundLocalDataSource2 getSoundLocalDataSource2();
    public abstract SoundRemoteDataSource getSoundRemoteDataSource();
    public abstract VideoLocalDataSource getVideoLocalDataSource();
    public abstract CloudItemRepository getCloudItemRepository();
    public abstract AudioRecorder getAudioRecorder();
    public abstract ItemEventsDispatcher getInputEventsDispatcher();
    public abstract EventBus getEventBus();
    public abstract SoundUploadingStarter getSoundUploadingStarter();
    public abstract SoundDownloadingStarter getSoundDownloadingStarter();
    public abstract PreviewDownloadStarter getPreviewDownloadingStarter();
    public abstract DownloadLinkLoadingStarter getDownloadLinkLoadingStarter();
    public abstract SoundLocalFileNameGenerator getSoundLocalFileNameGenerator();
    public abstract SoundCheckerStarter getSoundCheckerStarter();

    public abstract CommentPlayer getCommentPlayer();

    public abstract UpdatesFetcher getUpdatesFetcher();

    // TODO: перенести в подкомпонент
    public abstract NewItemsCloudFetcherFactory getNewItemsCloudFetcherFactory();

    public abstract ItemViewHolderFactoryNewAssistedFactory getItemViewHolderFactoryNewAssistedFactory();

    public abstract ItemVideoPlayer getItemVideoPlayer();

    public abstract FileDownloader getFileDownloader();

    // Этот метод не делать public
    abstract PlayerGUIAssistedFactory getPlayerGUIAssistedFactory();

    public PlayerGUI getPlayerGUI(PlayerView playerView, LifecycleOwner lifecycleOwner) {
        return getPlayerGUIAssistedFactory().create(playerView, lifecycleOwner);
    }

    // Этот метод не делать public
    abstract CommentPlayerNewAssistedFactory getCommentPlayerNewAssistedFactory();

    public CommentPlayerNew getCommentPlayerNew(PlayerGUI playerGUI,
                                                CommentPlayerStopController commentPlayerStopController) {
        return getCommentPlayerNewAssistedFactory().create(playerGUI, commentPlayerStopController);
    }
}
