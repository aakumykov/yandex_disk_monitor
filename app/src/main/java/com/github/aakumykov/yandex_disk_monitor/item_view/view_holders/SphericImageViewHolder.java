package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pano_viewer.PanoViewer;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class SphericImageViewHolder extends ItemViewHolder {

    private static final String TAG = SphericImageViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;
    private final ViewGroup mSphericImageView;
    private final PanoViewer mPanoViewer;

    public SphericImageViewHolder(@NonNull View itemView, @NonNull PanoViewer panoViewer,
                                  ViewHolderCallback callback) {
        super(itemView, callback);
        mPanoViewer = panoViewer;

        mPreviewView = itemView.findViewById(R.id.previewView);
        mSphericImageView = itemView.findViewById(R.id.sphericImageView);
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
        displayPreview(cloudItem.getPreviewFilePath());
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {

        final String imageFilePath = cloudItem.getImageFilePath();

        if (null != imageFilePath) {
            mPanoViewer.setTargetView(mSphericImageView);
            mPanoViewer.displayImage(imageFilePath);

            showView(mSphericImageView);
            hideView(mPreviewView);
        }
        else
            showError("Image file path is null");
    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {
        mPanoViewer.clear();
    }

    private void displayPreview(String imageFilePath) {

        showView(mPreviewView);

        final Uri fileUri = Uri.fromFile(new File(imageFilePath));

        Picasso.get().load(fileUri)
                .placeholder(R.drawable.ic_image_placeholder)
                .into(mPreviewView, new Callback() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onError(Exception e) {
                        showError(ExceptionUtils.getErrorMessage(e));
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }
}
