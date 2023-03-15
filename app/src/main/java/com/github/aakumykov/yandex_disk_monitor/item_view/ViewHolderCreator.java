package com.github.aakumykov.yandex_disk_monitor.item_view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.BusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;

public class ViewHolderCreator {

    private final LayoutInflater mLayoutInflater;
    protected final ViewHolderCallback mViewHolderCallback;

    public ViewHolderCreator(LayoutInflater layoutInflater, ViewHolderCallback viewHolderCallback) {
        mLayoutInflater = layoutInflater;
        mViewHolderCallback = viewHolderCallback;
    }


    public ItemViewHolder createViewHolder(int viewType, @NonNull ViewGroup parent) {
        switch (viewType) {
            case ItemViewType.BUSY:
                return createBusyViewHolder(parent);
            case ItemViewType.ERROR:
                return createErrorViewHolder(parent);
            default:
                return createSuccessViewHolder(parent);
        }
    }


    public ItemViewHolder createSuccessViewHolder(ViewGroup parent) {
        throw new RuntimeException("Этот метод нужно переопределить");
    }

    private ItemViewHolder createBusyViewHolder(ViewGroup parent) {
        return new BusyViewHolder(inflateLayout(R.layout.item_view_busy, parent), mViewHolderCallback);
    }

    private ItemViewHolder createErrorViewHolder(ViewGroup parent) {
        return new ErrorViewHolder(inflateLayout(R.layout.item_view_error, parent), mViewHolderCallback);
    }

    protected View inflateLayout(@LayoutRes int layoutRes, ViewGroup parent) {
        return mLayoutInflater.inflate(layoutRes, parent, false);
    }
}
