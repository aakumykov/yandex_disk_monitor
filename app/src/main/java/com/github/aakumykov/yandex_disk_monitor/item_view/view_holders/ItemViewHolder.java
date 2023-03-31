package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCommand;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemViewHolder extends RecyclerView.ViewHolder {

    protected final View mItemView;
    protected final TextView mNameView;
    private final ViewHolderCallback mViewHolderCallback;

    public ItemViewHolder(@NonNull View itemView, ViewHolderCallback callback) {
        super(itemView);
        mItemView = itemView;
        mNameView = itemView.findViewById(R.id.nameView);
        mViewHolderCallback = callback;
    }

    @CallSuper
    public void fill(CloudItem cloudItem) {
        mNameView.setText(cloudItem.name);
        itemView.setTag(R.id.key_view_holder, this);
        itemView.setTag(R.id.key_view_holder_payload, cloudItem);
    }

    protected void sendViewHolderCommand(@NonNull ViewHolderCommand command) {
        mViewHolderCallback.onViewHolderCommand(command);
    }


    protected void show(View view) {
        if (null != view)
            view.setVisibility(View.VISIBLE);
    }

    protected void hide(View view) {
        if (null != view)
            view.setVisibility(View.GONE);
    }

    public boolean hasRootView(View view) {
        return mItemView.equals(view);
    }

    protected void showView(View view) {
        if (null != view)
            view.setVisibility(View.VISIBLE);
    }

    protected void hideView(View view) {
        if (null != view)
            view.setVisibility(View.GONE);
    }
}
