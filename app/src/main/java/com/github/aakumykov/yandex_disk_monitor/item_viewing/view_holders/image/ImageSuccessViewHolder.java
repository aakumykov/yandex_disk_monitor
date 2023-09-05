package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.image;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.PreviewViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ImageSuccessViewHolder extends PreviewViewHolder {

    private static final String TAG = ImageSuccessViewHolder.class.getSimpleName();
    private final ImageView mImageView;
    private final TextView mErrorMessageView;

    public ImageSuccessViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);

        mImageView = itemView.findViewById(R.id.imageView);
        mErrorMessageView = itemView.findViewById(R.id.errorMessageView);
    }

    @Override
    public ImageView getPreviewView() {
        return mImageView;
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);

        mImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mItemClickCallback.onItemClicked(itemView, cloudItem);
            }
        });

        hideImageError();

        displayImage();
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {

    }

    private void displayImage() {

        final CloudItem cloudItem = getCurrentItem();
        final String imageFilePath = cloudItem.getImageFilePath();

        if (cloudItem.isImageFailed()) {
            showImageError(cloudItem.getImageError());
        }
        else if (null == imageFilePath) {
            showImageError(getString(R.string.ERROR_no_image_file_path));
        }
        else {

            Picasso.get().load(new File(imageFilePath))
                    .placeholder(R.drawable.ic_image_placeholder)
                    .into(mImageView, new Callback() {
                        @Override
                        public void onSuccess() {}

                        @Override
                        public void onError(Exception e) {
                            showImageError(ExceptionUtils.getErrorMessage(e));
                            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                        }
                    });
        }
    }

    private void showImageError(String errorMessage) {
        mImageView.setImageResource(R.drawable.ic_image_error);
        mErrorMessageView.setText(errorMessage);
        showView(mErrorMessageView);
    }

    private void hideImageError() {
        mErrorMessageView.setText("");
        hideView(mErrorMessageView);
    }
}
