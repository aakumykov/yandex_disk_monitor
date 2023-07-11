package com.github.aakumykov.yandex_disk_monitor.item_view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.BusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.IdleViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ImageViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.SphericalImageViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.VideoViewHolder;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;

public class ItemViewHolderFactory {

    private final LayoutInflater mLayoutInflater;
    private final ItemClickCallback mItemClickCallback = null;
    private final DualPageExoPlayer mDualPageExoPlayer;
    private ImageDownloadingStarter mImageDownloadingStarter;

    // TODO: dagger2
    public ItemViewHolderFactory(@NonNull Context context,
//                                 @NonNull ItemClickCallback itemClickCallback,
                                 @NonNull DualPageExoPlayer dualPageExoPlayer,
                                 @NonNull ImageDownloadingStarter imageDownloadingStarter) {
        mLayoutInflater = LayoutInflater.from(context);
//        mItemClickCallback = itemClickCallback;
        mDualPageExoPlayer = dualPageExoPlayer;
        mImageDownloadingStarter = imageDownloadingStarter;
    }


    public ItemViewHolder createViewHolder(int viewType, @NonNull ViewGroup parent) {
        switch (viewType) {
            case ItemViewType.BUSY:
                return busyViewHolder(parent);
            case ItemViewType.IMAGE:
                return imageViewHolder(parent);
            case ItemViewType.SPHERIC_IMAGE:
                return sphericImageViewHolder(parent);
            case ItemViewType.VIDEO:
                return videoViewHolder(parent);
            case ItemViewType.ERROR:
                return errorViewHolder(parent);
            default:
                throw new IllegalArgumentException("Неподдерживаемое значение viewType: "+viewType);
        }
    }

    private ItemViewHolder idleViewHolder(ViewGroup parent) {
        return new IdleViewHolder(inflateLayout(R.layout.item_view_idle, parent), mItemClickCallback);
    }

    private ItemViewHolder busyViewHolder(ViewGroup parent) {
        return new BusyViewHolder(inflateLayout(R.layout.item_view_busy, parent), mItemClickCallback,
                mImageDownloadingStarter);
    }

    private ItemViewHolder imageViewHolder(ViewGroup parent) {
        return new ImageViewHolder(inflateLayout(R.layout.item_view_image, parent), mItemClickCallback);
    }

    private ItemViewHolder sphericImageViewHolder(ViewGroup parent) {
        return new SphericalImageViewHolder(inflateLayout(R.layout.item_view_sheric_image, parent), mItemClickCallback);
    }

    private ItemViewHolder videoViewHolder(ViewGroup parent) {
        return new VideoViewHolder(inflateLayout(R.layout.item_view_video, parent), mItemClickCallback, mDualPageExoPlayer);
    }

    private ItemViewHolder errorViewHolder(ViewGroup parent) {
        return new ErrorViewHolder(inflateLayout(R.layout.item_view_error, parent), mItemClickCallback);
    }


    private View inflateLayout(@LayoutRes int layoutRes, ViewGroup parent) {
        return mLayoutInflater.inflate(layoutRes, parent, false);
    }
}
