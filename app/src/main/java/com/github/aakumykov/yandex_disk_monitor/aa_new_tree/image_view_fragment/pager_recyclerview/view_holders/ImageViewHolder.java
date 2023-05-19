package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders;

import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders.callbacks.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.chrisbanes.photoview.PhotoView;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ImageViewHolder extends ItemViewHolder {

    private static final String TAG = ItemViewHolder.class.getSimpleName();
    private final PhotoView mImageView;
    private final TextView mErrorView;

    public ImageViewHolder(View view, ViewHolderCallback callback) {
        super(view, callback);
        mImageView = view.findViewById(R.id.imageView);
        mErrorView = view.findViewById(R.id.errorMessageView);

        resetView();
    }


    // TODO: зачем тогда этот метод?
    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {

        final String imageFilePath = cloudItem.getImageFilePath();

        if (null == imageFilePath) {
            showError("ImageFilePath is null");
            return;
        }

        final File imageFile = new File(imageFilePath);
        final Uri imageUri = Uri.fromFile(imageFile);

        Picasso.get().load(imageUri)
                .error(R.drawable.ic_image_error)
                .into(mImageView, new Callback() {
                    @Override
                    public void onSuccess() {
                        hideError();
                    }

                    @Override
                    public void onError(Exception e) {
                        showError(ExceptionUtils.getErrorMessage(e));
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {
        Picasso.get().cancelRequest(mImageView);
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
