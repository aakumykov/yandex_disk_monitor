package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders.BusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders.IdleViewHolder;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders.SuccessViewHolder;

public class ItemViewHolderFactory {

    private final LayoutInflater mLayoutInflater;
    private final ViewHolderCallback mViewHolderCallback;


    public ItemViewHolderFactory(Context context, ViewHolderCallback viewHolderCallback) {
        mLayoutInflater = LayoutInflater.from(context);
        mViewHolderCallback = viewHolderCallback;
    }


    public ItemViewHolder createViewHolder(int viewType, @NonNull ViewGroup parent) {
        switch (viewType) {
            case ItemViewType.IDLE:
                return idleViewHolder(parent);
            case ItemViewType.BUSY:
                return busyViewHolder(parent);
            case ItemViewType.SUCCESS:
                return successViewHolder(parent);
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

    private ItemViewHolder successViewHolder(ViewGroup parent) {
        return new SuccessViewHolder(inflateLayout(R.layout.item_view_success, parent), mViewHolderCallback);
    }

    private ItemViewHolder errorViewHolder(ViewGroup parent) {
        return new ErrorViewHolder(inflateLayout(R.layout.item_view_error, parent), mViewHolderCallback);
    }


    private View inflateLayout(@LayoutRes int layoutRes, ViewGroup parent) {
        return mLayoutInflater.inflate(layoutRes, parent, false);
    }
}
