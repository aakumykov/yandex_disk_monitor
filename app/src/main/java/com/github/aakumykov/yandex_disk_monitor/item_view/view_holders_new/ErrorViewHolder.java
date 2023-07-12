package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;

public abstract class ErrorViewHolder extends BasicViewHolder {

    public ErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
    }
}
