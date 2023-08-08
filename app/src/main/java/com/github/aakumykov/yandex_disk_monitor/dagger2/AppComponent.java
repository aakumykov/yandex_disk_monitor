package com.github.aakumykov.yandex_disk_monitor.dagger2;

import com.github.aakumykov.okhttp_file_downloader.FileDownloader;
import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.ItemEventsDispatcher;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.ObservableAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.dagger2.mo.DirsModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.AppModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.CloudAdaptersModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.DAOModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.DataSourcesModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.EventBusModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.ExoPlayerModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.FileDownloaderModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.FileNameGeneratorsModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.InputEventsDispatcherModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.RepositoryModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.SoundPlayerModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.SoundRecorderModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.UpdatesFetcherModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.ViewModelsModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.WorkManagerModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.WorkerStartersModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.YandexDiskModule;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player_new.DualPageExoPlayerNew;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.SoundLocalFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector.ImageViewTypeDetector;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector.VideoViewTypeDetector;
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
        SoundPlayerModule.class,
        EventBusModule.class,
        InputEventsDispatcherModule.class,
        DirsModule.class,
        FileNameGeneratorsModule.class,
        ExoPlayerModule.class,
        FileDownloaderModule.class
})
public interface AppComponent {

    ViewModelsFactory getViewModelsFactory();
    AppPreferences getAppPreferences();
    ObservableAppPreferences getObservableAppPreferences();
    SoundLocalDataSource getSoundLocalDataSource();
    SoundLocalDataSource2 getSoundLocalDataSource2();
    SoundRemoteDataSource getSoundRemoteDataSource();
    VideoLocalDataSource getVideoLocalDataSource();
    CloudItemRepository getCloudItemRepository();
    AudioRecorder getAudioRecorder();
    ItemEventsDispatcher getInputEventsDispatcher();
    EventBus getEventBus();
    SoundUploadingStarter getSoundUploadingStarter();
    SoundDownloadingStarter getSoundDownloadingStarter();
    PreviewDownloadStarter getPreviewDownloadingStarter();
    DownloadLinkLoadingStarter getDownloadLinkLoadingStarter();
    SoundLocalFileNameGenerator getSoundLocalFileNameGenerator();
    SoundCheckerStarter getSoundCheckerStarter();

    CommentPlayer getCommentPlayer();

    ImageViewTypeDetector getImageViewTypeDetector();
    VideoViewTypeDetector getVideoViewTypeDetector();
    ItemViewTypeDetectorFactory getItemViewTypeDetectorFactory();

    UpdatesFetcher getUpdatesFetcher();

    // TODO: перенести в подкомпонент
    NewItemsCloudFetcherFactory getNewItemsCloudFetcherFactory();

    DualPageExoPlayer getDualPageExoPlayer();
    DualPageExoPlayerNew getDualPageExoPlayerNew();

    ItemViewHolderFactoryAssistedFactory getItemViewHolderFactoryAssistedFactory();
    ItemViewHolderFactoryNewAssistedFactory getItemViewHolderFactoryNewAssistedFactory();

    ItemVideoPlayer getItemVideoPlayer();

    FileDownloader getFileDownloader();
}
