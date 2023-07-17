package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public abstract class BasicViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = BasicViewHolder.class.getSimpleName();
    private final TextView mFileNameView;
    protected final ItemClickCallback mItemClickCallback;
    private CloudItem mCurrentItem;

    public BasicViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView);
        mItemClickCallback = itemClickCallback;
        mFileNameView = itemView.findViewById(R.id.fileNameView);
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

    protected void showImageLoadingError(final String tag, Exception e) {
        final String errorMsg = ExceptionUtils.getErrorMessage(e);
        showToast(R.string.error_loading_preview);
        Log.e(tag, "showImageLoadingError: "+errorMsg);
    }

    protected void showToast(@StringRes int strRes) {
        Toast.makeText(itemView.getContext(), strRes, Toast.LENGTH_SHORT).show();
    }

    protected void loadImageInto(final ImageView targetImageView, final File imageFile, final String loggingTag) {

        Picasso.get().load(imageFile)
                .into(targetImageView, new Callback() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onError(Exception e) {
                        showImageLoadingError(loggingTag, e);
                    }
                });
    }

    public void prepareForViewing(CloudItem cloudItem) {
        Log.d(TAG, "prepareForViewing() called with: cloudItem = [" + cloudItem + "]");
    }

    public void releaseFromViewing(CloudItem cloudItem) {
        Log.d(TAG, "releaseFromViewing() called with: cloudItem = [" + cloudItem + "]");
    }
}
