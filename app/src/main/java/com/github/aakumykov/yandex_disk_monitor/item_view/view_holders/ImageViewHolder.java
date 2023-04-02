package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.chrisbanes.photoview.PhotoView;

public class ImageViewHolder extends ContentReadyViewHolder {

    private final PhotoView mImageView;
    private final TextView mErrorView;

    public ImageViewHolder(View view, ViewHolderCallback callback) {
        super(view, callback);
        mImageView = view.findViewById(R.id.imageView);
        mErrorView = view.findViewById(R.id.errorMessageView);

        resetView();
    }


    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
    }

    public ImageView getImageView() {
        return mImageView;
    }

    public void showError(String errorMsg) {
        mErrorView.setText(errorMsg);
        showView(mErrorView);
    }

    public void hideError() {
        mErrorView.setText("");
        hideView(mErrorView);
    }


    private void resetView() {
        mImageView.setImageResource(R.drawable.ic_image_placeholder);
        showView(mImageView);
        hideView(mErrorView);
    }
}
