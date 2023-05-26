package com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders.BusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders.IdleViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders.ImageViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders.SphericalImageViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders.VideoViewHolder;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.ItemClickCallback;

public class ItemViewHolderFactory {

    private final LayoutInflater mLayoutInflater;
    private final ViewHolderCallback mViewHolderCallback; // TODO: удалить это поле
    private final ItemClickCallback mItemClickCallback;
    private final DualPageExoPlayer mDualPageExoPlayer;

    public ItemViewHolderFactory(@NonNull Context context,
                                 @NonNull ViewHolderCallback viewHolderCallback,
                                 @NonNull ItemClickCallback itemClickCallback,
                                 @NonNull DualPageExoPlayer dualPageExoPlayer) {
        mLayoutInflater = LayoutInflater.from(context);
        mViewHolderCallback = viewHolderCallback;
        mItemClickCallback = itemClickCallback;
        mDualPageExoPlayer = dualPageExoPlayer;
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
        return new IdleViewHolder(inflateLayout(R.layout.item_view_idle, parent), mViewHolderCallback);
    }

    private ItemViewHolder busyViewHolder(ViewGroup parent) {
        return new BusyViewHolder(inflateLayout(R.layout.item_view_busy, parent), mViewHolderCallback);
    }

    private ItemViewHolder imageViewHolder(ViewGroup parent) {
        return new ImageViewHolder(inflateLayout(R.layout.item_view_image, parent), mViewHolderCallback);
    }

    private ItemViewHolder sphericImageViewHolder(ViewGroup parent) {
        return new SphericalImageViewHolder(
                inflateLayout(R.layout.item_view_sheric_image, parent),
                mViewHolderCallback);
    }

    private ItemViewHolder videoViewHolder(ViewGroup parent) {
        return new VideoViewHolder(inflateLayout(R.layout.item_view_video, parent), mDualPageExoPlayer,
                mViewHolderCallback);
    }

    private ItemViewHolder errorViewHolder(ViewGroup parent) {
        return new ErrorViewHolder(inflateLayout(R.layout.item_view_error, parent), mViewHolderCallback);
    }


    private View inflateLayout(@LayoutRes int layoutRes, ViewGroup parent) {
        return mLayoutInflater.inflate(layoutRes, parent, false);
    }
}
