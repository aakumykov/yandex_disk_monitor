package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders;

import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders.callbacks.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders.callbacks.ViewHolderCommand;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = ItemViewHolder.class.getSimpleName();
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
        displayItemNameIfNeeded(cloudItem.name);
        itemView.setTag(R.id.key_view_holder, this);
        itemView.setTag(R.id.key_view_holder_payload, cloudItem);
    }


    @Deprecated
    protected void sendViewHolderCommand(@NonNull ViewHolderCommand command) {
        mViewHolderCallback.onViewHolderCommand(command);
    }


    public abstract void prepare(@NonNull CloudItem cloudItem);

    public abstract void release(@NonNull CloudItem cloudItem);


    protected void showView(View view) {
        if (null != view)
            view.setVisibility(View.VISIBLE);
    }

    protected void hideView(View view) {
        if (null != view)
            view.setVisibility(View.GONE);
    }


    private void displayItemNameIfNeeded(String name) {
        if (null != mNameView)
            mNameView.setText(name);
    }


    protected void showError(String errorMsg) {
        TextView errorMessageView = mItemView.findViewById(R.id.errorMessageView);
        if (null != errorMessageView)
            errorMessageView.setText(errorMsg);
        else
            Log.w(TAG, "errorMessageView not found");
    }
}
