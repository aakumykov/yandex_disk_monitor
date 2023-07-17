package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class BasicViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = BasicViewHolder.class.getSimpleName();
    private final TextView mFileNameView;
    protected final ItemClickCallback mItemClickCallback;
    private CloudItem mCurrentItem;

    public BasicViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView);
        mItemClickCallback = itemClickCallback;
        mFileNameView = itemView.findViewById(R.id.fileNameView);

        final TextView fileNameView = itemView.findViewById(R.id.fileNameView);
        final TextView progressMessageView = itemView.findViewById(R.id.progressMessage);
        Log.d(TAG, "fileNameView: "+fileNameView);
        Log.d(TAG, "progressMessageView: "+progressMessageView);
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
        itemView.setTag(R.id.key_view_holder, this);
    }

    private void storeCloudItemInViewTag(CloudItem cloudItem) {
        itemView.setTag(R.id.key_view_holder_payload, cloudItem);
    }

    protected CloudItem currentItem() {
        return mCurrentItem;
    }


    protected String getString(@StringRes int strRes) {
        return itemView.getResources().getString(strRes);
    }
}
