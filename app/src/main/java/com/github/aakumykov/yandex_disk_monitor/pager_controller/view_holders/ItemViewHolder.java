package com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.ViewHolderCommand;

public abstract class ItemViewHolder extends RecyclerView.ViewHolder {

    private final ViewHolderCallback mViewHolderCallback;
    protected final TextView mNameView;

    public ItemViewHolder(@NonNull View itemView, ViewHolderCallback callback) {
        super(itemView);
        mViewHolderCallback = callback;
        mNameView = itemView.findViewById(R.id.nameView);
    }

    @CallSuper
    public void fill(CloudItem cloudItem) {
        mNameView.setText(cloudItem.name);
    }

    protected void sendViewHolderCommand(@NonNull ViewHolderCommand command) {
        mViewHolderCallback.onViewHolderCommand(command);
    }
}
