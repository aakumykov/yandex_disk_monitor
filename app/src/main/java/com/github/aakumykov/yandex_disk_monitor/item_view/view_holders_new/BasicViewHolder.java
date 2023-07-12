package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class BasicViewHolder extends RecyclerView.ViewHolder {

    private View mItemView;
    protected ItemClickCallback mItemClickCallback;

    public BasicViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView);
        mItemView = itemView;
        mItemClickCallback = itemClickCallback;
    }

    @Nullable
    protected <T extends View> T findView(@IdRes int viewId) {
        return mItemView.findViewById(viewId);
    }

    public abstract void fill(@NonNull CloudItem cloudItem);
}
