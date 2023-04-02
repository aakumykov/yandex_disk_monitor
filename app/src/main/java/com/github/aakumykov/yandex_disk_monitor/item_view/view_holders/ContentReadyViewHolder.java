package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;

public abstract class ContentReadyViewHolder extends ItemViewHolder {

    public ContentReadyViewHolder(@NonNull View itemView, ViewHolderCallback callback) {
        super(itemView, callback);
    }
}
