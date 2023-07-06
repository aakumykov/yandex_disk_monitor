package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.SoundDownloader;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recorder_view_model2.RecorderViewModel;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.ViewModelKey;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.ListingRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.room.CloudItemRecorderDAO;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.github.aakumykov.yandex_disk_monitor.view_models.ItemsGridViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.NewItemsCloudFetcherFactory;
import com.github.aakumykov.yandex_disk_monitor.view_models.PageTitleViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.global_actions.GlobalActionsViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModelOld;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ItemViewViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.ItemInteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.PageInteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.RecorderInteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.list_view_model.ListViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.navigation.NavigationViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.preparation.PreparationViewModel;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.yandex_disk_client.YandexDiskClient;

import javax.inject.Provider;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoMap;

@Module
public class ViewModelsModule {

    // PreparationViewModel
    @Provides
    @IntoMap
    @ViewModelKey(PreparationViewModel.class)
    ViewModel providePreparationViewModel(
            AppPreferences appPreferences,
            YandexDiskClient yandexDiskClient,
            CloudItemRepository cloudItemRepository
    ) {
        return new PreparationViewModel(appPreferences,
                yandexDiskClient,
                cloudItemRepository);
    }


    // ListViewModel
    @Provides
    @IntoMap
    @ViewModelKey(ListViewModel.class)
    ViewModel provideListViewModel(
            CloudItemRepository cloudItemRepository,
            ListingRepository listingRepository,
            UpdatesFetcher updatesFetcher,
            TimeRepository timeRepository,
            AppPreferences appPreferences,
            PreviewDownloadStarter previewDownloadStarter,
            DownloadLinkLoadingStarter downloadLinkLoadingStarter,
            ImageDownloadingStarter imageDownloadingStarter,
            SoundCheckerStarter soundCheckerStarter,
            SoundDownloadingStarter soundDownloadingStarter,
            SoundUploadingStarter soundUploadingStarter
    ) {
        return new ListViewModel(
                cloudItemRepository,
                listingRepository,
                updatesFetcher,
                timeRepository,
                appPreferences,
                previewDownloadStarter,
                downloadLinkLoadingStarter,
                imageDownloadingStarter,
                soundCheckerStarter,
                soundDownloadingStarter,
                soundUploadingStarter
        );
    }

    // ImageViewViewModelOld
    @Provides
    @IntoMap
    @ViewModelKey(ImageViewViewModelOld.class)
    ViewModel provideImageViewViewModel(CloudItemRepository cloudItemRepository,
                                  ImageDownloadingStarter imageDownloadingStarter,
                                  DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                                  SoundCheckerStarter soundCheckerStarter
    ) {
        return new ImageViewViewModelOld(cloudItemRepository,
                imageDownloadingStarter,
                downloadLinkLoadingStarter,
                soundCheckerStarter);
    }

    // ItemViewViewModel
    @Provides
    @IntoMap
    @ViewModelKey(ItemViewViewModel.class)
    ViewModel provideImageViewViewModel2(CloudItemRepository cloudItemRepository,
                                  ImageDownloadingStarter imageDownloadingStarter,
                                  DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                                  SoundCheckerStarter soundCheckerStarter,
                                 VideoDownloadingStarter videoDownloadingStarter
    ) {
        return new ItemViewViewModel(cloudItemRepository,
                imageDownloadingStarter,
                downloadLinkLoadingStarter,
                soundCheckerStarter,
                videoDownloadingStarter);
    }

    // RecorderViewModel
    @Provides
    @IntoMap
    @ViewModelKey(RecorderViewModel.class)
    ViewModel provideRecorderViewModel(AppPreferences appPreferences,
                                        CloudItemRecorderDAO cloudItemRecorderDAO,
                                        SoundUploadingStarter soundUploadingStarter
    ) {
        return new RecorderViewModel(appPreferences, cloudItemRecorderDAO, soundUploadingStarter);
    }


    // ItemInteractionViewModel
    @Provides
    @IntoMap
    @ViewModelKey(ItemInteractionViewModel.class)
    ViewModel provideInteractionViewModel() {
        return new ItemInteractionViewModel();
    }


    // RecorderInteractionViewModel
    @Provides
    @IntoMap
    @ViewModelKey(RecorderInteractionViewModel.class)
    ViewModel provideRecorderInteractionViewModel() {
        return new RecorderInteractionViewModel();
    }

    // PageInteractionViewModel
    @Provides
    @IntoMap
    @ViewModelKey(PageInteractionViewModel.class)
    ViewModel providePageInteractionViewModel() {
        return new PageInteractionViewModel();
    }


    @Provides
    @IntoMap
    @ViewModelKey(ItemsGridViewModel.class)
    ViewModel provideListViewModel2(AppPreferences appPreferences,
                                    CloudItemRepository cloudItemRepository,
                                    YandexDiskClient yandexDiskClient,
                                    NewItemsCloudFetcherFactory newItemsCloudFetcherFactory,
                                    PreviewDownloadStarter previewDownloadStarter,
                                    DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                                    Provider<SoundDownloader> soundDownloaderProvider
    ) {
        return new ItemsGridViewModel(
                appPreferences,
                cloudItemRepository,
                yandexDiskClient,
                newItemsCloudFetcherFactory,
                previewDownloadStarter,
                downloadLinkLoadingStarter,
                soundDownloaderProvider);
    }

    @Provides
    @IntoMap
    @ViewModelKey(PageTitleViewModel.class)
    ViewModel providePageTitleViewModel() {
        return new PageTitleViewModel();
    }


    @Provides
    @IntoMap
    @ViewModelKey(NavigationViewModel.class)
    ViewModel provideNavigationViewModel() {
        return new NavigationViewModel();
    }

    @Provides
    @IntoMap
    @ViewModelKey(GlobalActionsViewModel.class)
    ViewModel provideGlobalActionsViewModel() {
        return new GlobalActionsViewModel();
    }
}
