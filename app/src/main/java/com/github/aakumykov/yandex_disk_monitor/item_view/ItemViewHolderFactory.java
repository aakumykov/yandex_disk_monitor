package com.github.aakumykov.yandex_disk_monitor.item_view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.DownloadLinkNoPreviewViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.NothingViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.PreviewNoDownloadLinkViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.UnknownViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.image.ImageBusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.image.ImageErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.image.ImageIdleViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.image.ImageSuccessViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.panorama.PanoramaBusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.panorama.PanoramaErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.panorama.PanoramaSuccessViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.video.VideoBusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.video.VideoErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.video.VideoIdleViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.video.VideoSuccessViewHolder;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;

import dagger.assisted.Assisted;
import dagger.assisted.AssistedInject;

public class ItemViewHolderFactory {

    private final LayoutInflater mLayoutInflater;
    private final LifecycleOwner mLifecycleOwner;
    private final ItemClickCallback mItemClickCallback;
    private final ItemVideoPlayer mItemVideoPlayer;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final VideoDownloadingStarter mVideoDownloadingStarter;
    private final SoundDownloadingStarter mSoundDownloadingStarter;
    private final CloudItemRepository mCloudItemRepository;
    private final WorkManager mWorkManager;

    @AssistedInject
    public ItemViewHolderFactory(@Assisted Context context,
                                 @Assisted LifecycleOwner lifecycleOwner,
                                 @Assisted ItemClickCallback itemClickCallback,
                                 DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                                 PreviewDownloadStarter previewDownloadStarter,
                                 ImageDownloadingStarter imageDownloadingStarter,
                                 VideoDownloadingStarter videoDownloadingStarter,
                                 SoundDownloadingStarter soundDownloadingStarter,
                                 CloudItemRepository cloudItemRepository,
                                 ItemVideoPlayer itemVideoPlayer,
                                 WorkManager workManager
    ) {
        mLayoutInflater = LayoutInflater.from(context);
        mItemClickCallback = itemClickCallback;

        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mPreviewDownloadStarter = previewDownloadStarter;
        mImageDownloadingStarter = imageDownloadingStarter;
        mVideoDownloadingStarter = videoDownloadingStarter;
        mSoundDownloadingStarter = soundDownloadingStarter;

        // TODO: заменить на ограниченной функциональности класс
        mCloudItemRepository = cloudItemRepository;

        mItemVideoPlayer = itemVideoPlayer;
        mLifecycleOwner = lifecycleOwner;
        mWorkManager = workManager;
    }


    public BasicViewHolder createViewHolder(int viewType, @NonNull ViewGroup parent) {

        // Неизвестный
        if (ItemViewType.UNKNOWN.ordinal() == viewType)
            return unknownViewHolder(parent);

        // Нет/есть базовые компоненты
        if (ItemViewType.NOTHING.ordinal() == viewType)
            return nothingViewHolder(parent);

        if (ItemViewType.NO_PREVIEW.ordinal() == viewType)
            return downloadLinkNoPreviewVH(parent);

        if (ItemViewType.NO_DOWNLOAD_LINK.ordinal() == viewType)
            return previewNoDownloadLinkVH(parent);

        // Изображение
        if (ItemViewType.IMAGE_IDLE.ordinal() == viewType)
            return imageIdleVH(parent);

        if (ItemViewType.IMAGE_BUSY.ordinal() == viewType)
            return imageBusyVH(parent);

        if (ItemViewType.IMAGE_SUCCESS.ordinal() == viewType)
            return imageSuccessVH(parent);

        if (ItemViewType.IMAGE_ERROR.ordinal() == viewType)
            return imageErrorVH(parent);

        // Видео
        if (ItemViewType.VIDEO_IDLE.ordinal() == viewType)
            return videoIdleVH(parent);

        if (ItemViewType.VIDEO_BUSY.ordinal() == viewType)
            return videoBusyVH(parent);

        if (ItemViewType.VIDEO_SUCCESS.ordinal() == viewType)
            return videoSuccessVH(parent);

        if (ItemViewType.VIDEO_ERROR.ordinal() == viewType)
            return videoErrorVH(parent);

        // Панорама
        if (ItemViewType.PANO_BUSY.ordinal() == viewType)
            return panoBusyVH(parent);

        if (ItemViewType.PANO_SUCCESS.ordinal() == viewType)
            return panoSuccessVH(parent);

        if (ItemViewType.PANO_ERROR.ordinal() == viewType)
            return panoErrorVH(parent);

        throw new IllegalArgumentException("Неизвестный тип элемента: "+viewType);
    }


    // Неизвестный тип элемента (аномальная ситуация)
    private BasicViewHolder unknownViewHolder(ViewGroup parent) {
        return new UnknownViewHolder(inflateLayout(R.layout.view_holder_unknown, parent), mItemClickCallback);
    }

    // Нет эскиза и ссылки на скачивание
    private BasicViewHolder nothingViewHolder(ViewGroup parent) {
        return new NothingViewHolder(inflateLayout(R.layout.view_holder_busy, parent), mItemClickCallback,
                mPreviewDownloadStarter);
    }

    // Есть ссылка, нет эскиза
    private BasicViewHolder downloadLinkNoPreviewVH(ViewGroup parent) {
        return new DownloadLinkNoPreviewViewHolder(inflateLayout(R.layout.view_holder_busy, parent), mItemClickCallback,
                mPreviewDownloadStarter);
    }

    // Есть эскиз, нет ссылки
    private BasicViewHolder previewNoDownloadLinkVH(ViewGroup parent) {
        return new PreviewNoDownloadLinkViewHolder(inflateLayout(R.layout.view_holder_busy_with_preview, parent), mItemClickCallback,
                mDownloadLinkLoadingStarter);
    }


    // Изображение
    private BasicViewHolder imageIdleVH(ViewGroup parent) {
        return new ImageIdleViewHolder(inflateLayout(R.layout.view_holder_busy, parent), mItemClickCallback,
                mImageDownloadingStarter);
    }

    private BasicViewHolder imageBusyVH(ViewGroup parent) {
        return new ImageBusyViewHolder(inflateLayout(R.layout.view_holder_busy_with_preview, parent), mItemClickCallback);
    }

    private BasicViewHolder imageSuccessVH(ViewGroup parent) {
        return new ImageSuccessViewHolder(
                inflateLayout(R.layout.view_holder_image_success, parent),
                mItemClickCallback,
                mCommentPlayer,
                mCommentPlayerGUI,
                mCommentPlayerSubscriptionHelper);
    }

    private BasicViewHolder imageErrorVH(ViewGroup parent) {
        return new ImageErrorViewHolder(inflateLayout(R.layout.view_holder_error, parent), mItemClickCallback,
                mCloudItemRepository);
    }

    // Видео
    private BasicViewHolder videoIdleVH(ViewGroup parent) {
        return new VideoIdleViewHolder(inflateLayout(R.layout.view_holder_video_idle, parent), mItemClickCallback,
                mVideoDownloadingStarter);
    }

    private BasicViewHolder videoBusyVH(ViewGroup parent) {
        return new VideoBusyViewHolder(inflateLayout(R.layout.view_holder_video_busy, parent), mItemClickCallback,
                mVideoDownloadingStarter, mWorkManager, mCloudItemRepository, mLifecycleOwner);
    }

    private BasicViewHolder videoSuccessVH(ViewGroup parent) {
        return new VideoSuccessViewHolder(
                inflateLayout(R.layout.view_holder_video_success, parent),
                mLifecycleOwner,
                mItemClickCallback,
                mItemVideoPlayer);
    }

    private BasicViewHolder videoErrorVH(ViewGroup parent) {
        return new VideoErrorViewHolder(inflateLayout(R.layout.view_holder_error, parent), mItemClickCallback,
                mCloudItemRepository);
    }


    // Панорама
    private BasicViewHolder panoBusyVH(ViewGroup parent) {
        return new PanoramaBusyViewHolder(inflateLayout(R.layout.item_view_idle, parent), mItemClickCallback);
    }

    private BasicViewHolder panoSuccessVH(ViewGroup parent) {
        return new PanoramaSuccessViewHolder(inflateLayout(R.layout.view_holder_panorama, parent), mItemClickCallback);
    }

    private BasicViewHolder panoErrorVH(ViewGroup parent) {
        return new PanoramaErrorViewHolder(inflateLayout(R.layout.view_holder_error, parent), mItemClickCallback);
    }


    /*private BasicViewHolder idleViewHolder(ViewGroup parent) {
        return new IdleViewHolder(inflateLayout(R.layout.item_view_idle, parent), mItemClickCallback);
    }

    private BasicViewHolder busyViewHolder(ViewGroup parent) {
        return new BusyViewHolder(inflateLayout(R.layout.item_view_busy, parent), mItemClickCallback,
                mImageDownloadingStarter);
    }

    private BasicViewHolder imageViewHolder(ViewGroup parent) {
        return new ImageViewHolder(inflateLayout(R.layout.item_view_image, parent), mItemClickCallback);
    }

    private BasicViewHolder sphericImageViewHolder(ViewGroup parent) {
        return new SphericalImageViewHolder(inflateLayout(R.layout.item_view_sheric_image, parent), mItemClickCallback);
    }

    private BasicViewHolder videoViewHolder(ViewGroup parent) {
        return new VideoViewHolder(inflateLayout(R.layout.item_view_video, parent), mItemClickCallback, mDualPageExoPlayer);
    }

    private BasicViewHolder errorViewHolder(ViewGroup parent) {
        return new ErrorViewHolder(inflateLayout(R.layout.item_view_error, parent), mItemClickCallback);
    }*/


    private View inflateLayout(@LayoutRes int layoutRes, ViewGroup parent) {
        return mLayoutInflater.inflate(layoutRes, parent, false);
    }
}
