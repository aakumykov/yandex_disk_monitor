package com.github.aakumykov.yandex_disk_monitor.image_view_recyclerview;

import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.chrisbanes.photoview.PhotoView;

import java.io.File;

public class ImageViewHolder extends RecyclerView.ViewHolder{

    private final PhotoView mImageView;
    private final ProgressBar mProgressBar;
    private final ImageView mImageErrorIcon;
    private final TextView mImageErrorMessage;
    private final Button mImageActionButton;


    public ImageViewHolder(@NonNull View itemView) {
        super(itemView);
        mImageView = itemView.findViewById(R.id.imageView);
        mProgressBar = itemView.findViewById(R.id.imageProgressBar);
        mImageErrorIcon = itemView.findViewById(R.id.image_error_icon);
        mImageErrorMessage = itemView.findViewById(R.id.image_error_message);
        mImageActionButton = itemView.findViewById(R.id.imageActionButton);
    }


    public void fill(CloudItem cloudItem) {

        final OpState imageState = cloudItem.getImageState();

        switch (imageState) {
            case IDLE:
                showIdleState();
                break;

            case BUSY:
                showBusyState();
                break;

            case SUCCESS:
                showSuccessState(cloudItem);
                break;

            case ERROR:
                showErrorState(cloudItem);
                break;

            default:
                EnumUtils.throwUnknownValue(imageState);
        }
    }


    private void showIdleState() {
        hideImageError();
        mImageView.setImageResource(R.drawable.ic_image_placeholder);
    }

    private void showBusyState() {
        hideImageError();
        showImageProgressBar();
    }

    private void showSuccessState(CloudItem cloudItem) {
        hideImageProgressBar();
        hideImageError();
        showImage(cloudItem);
    }

    private void showErrorState(CloudItem cloudItem) {
        hideImageProgressBar();
        showImageError(cloudItem);
    }


    private void showImage(CloudItem cloudItem) {
        final String filePath = cloudItem.getImageFilePath();
        final File file = new File(filePath);
        final Uri fileUri = Uri.fromFile(file);
        mImageView.setImageURI(fileUri);
    }


    private void showImageError(CloudItem cloudItem) {
        mImageErrorMessage.setText(cloudItem.getImageError());
        mImageErrorMessage.setVisibility(View.VISIBLE);
        mImageErrorIcon.setVisibility(View.VISIBLE);
    }

    private void hideImageError() {
        mImageErrorMessage.setText("");
        mImageErrorMessage.setVisibility(View.GONE);
        mImageErrorIcon.setVisibility(View.GONE);
    }


    private void showImageProgressBar() {
        mProgressBar.setVisibility(View.VISIBLE);
    }

    private void hideImageProgressBar() {
        mProgressBar.setVisibility(View.GONE);
    }
}
