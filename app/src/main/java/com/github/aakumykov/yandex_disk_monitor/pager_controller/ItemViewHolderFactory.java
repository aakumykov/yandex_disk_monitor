package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;

public class ItemViewHolderFactory {

    private final LayoutInflater mLayoutInflater;

    public ItemViewHolderFactory(Context context) {
        mLayoutInflater = LayoutInflater.from(context);
    }

    public CloudItemViewHolder createViewHolder(int viewType, @NonNull ViewGroup parent) {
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

    private CloudItemViewHolder idleViewHolder(ViewGroup parent) {
        return new IdleViewHolder(inflateLayout(R.layout.item_view_idle, parent));
    }

    private CloudItemViewHolder busyViewHolder(ViewGroup parent) {
        return new BusyViewHolder(inflateLayout(R.layout.item_view_busy, parent));
    }

    private CloudItemViewHolder successViewHolder(ViewGroup parent) {
        return new SuccessViewHolder(inflateLayout(R.layout.item_view_success, parent));
    }

    private CloudItemViewHolder errorViewHolder(ViewGroup parent) {
        return new ErrorViewHolder(inflateLayout(R.layout.item_view_error, parent));
    }


    private View inflateLayout(@LayoutRes int layoutRes, ViewGroup parent) {
        return mLayoutInflater.inflate(layoutRes, parent, false);
    }
}
