package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.CallSuper;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class BasicViewHolder extends RecyclerView.ViewHolder {

    private final View mItemView;
    private final TextView mFileNameView;
    protected final ItemClickCallback mItemClickCallback;
    @Nullable private CloudItem mCurrentItem;

    public BasicViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView);
        mItemView = itemView;
        mItemClickCallback = itemClickCallback;

        // TODO: переименовать в fileNameView
        mFileNameView = itemView.findViewById(R.id.nameView);
    }

    protected <T extends View> T findView(@IdRes int viewId) {
        return mItemView.findViewById(viewId);
    }

    @CallSuper
    public void fill(@NonNull CloudItem cloudItem) {
        mCurrentItem = cloudItem;

        displayFileName(cloudItem);
        storeViewHolderInViewTag();
        storeCloudItemInViewTag(cloudItem);
    }

    private void displayFileName(CloudItem cloudItem) {
        if (null != mFileNameView)
            mFileNameView.setText(cloudItem.fileName);
    }


    private void storeViewHolderInViewTag() {
        mItemView.setTag(R.id.key_view_holder, this);
    }

    private void storeCloudItemInViewTag(CloudItem cloudItem) {
        mItemView.setTag(R.id.key_view_holder_payload, cloudItem);
    }

    @Nullable
    protected CloudItem getCurrentItem() {
        return mCurrentItem;
    }
}
