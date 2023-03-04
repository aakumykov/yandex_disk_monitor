package com.github.aakumykov.yandex_disk_monitor;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.Picasso;

import java.io.File;

public class CloudItemViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = CloudItemViewHolder.class.getSimpleName();
    private final ImageView mImageView;
    private final TextView mErrorMessageView;
    private ProgressBar mProgressBar;

    // FIXME: вообще-то это влзлагание на VH есвойственных ему функций...
    private final ImageDownloadingStarter mImageDownloadingStarter;


    public CloudItemViewHolder(@NonNull View itemView) {
        super(itemView);
        mImageDownloadingStarter = App.getAppComponentStatic().getImageDownloadingStarter();

        mImageView = itemView.findViewById(R.id.imageView);
        mErrorMessageView = itemView.findViewById(R.id.errorMessageView);
        mProgressBar = itemView.findViewById(R.id.progressBar);
    }


    public void fill(CloudItem cloudItem) {
        Log.d(TAG, "fill()");

        final OpState imageState = cloudItem.getImageState();

        switch (imageState) {
            case IDLE:
                startLoadingImage(cloudItem);
                break;

            case BUSY:
                showBusy();
                break;

            case SUCCESS:
                showImage(cloudItem);
                break;

            case ERROR:
                showError(cloudItem);
                break;
            default:
                EnumUtils.throwUnknownValue(imageState);
        }
    }


    private void startLoadingImage(CloudItem cloudItem) {
        mImageDownloadingStarter.loadImageFor(cloudItem);
    }

    private void showBusy() {
        showProgressBar();
        hideError();
    }

    private void showImage(CloudItem cloudItem) {
//        Log.d(TAG, "showImage(): " + cloudItem.name);

        hideProgressBar();
        hideError();

        final String filePath = cloudItem.getImageFilePath();
        if (null == filePath) {
            showError(R.string.file_path_is_null);
            return;
        }

        final File imageFile = new File(cloudItem.getImageFilePath());

        Picasso.get().load(imageFile)
                .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                .into(mImageView, new Callback() {
                    @Override
                    public void onSuccess() {
                        mImageView.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onError(Exception e) {
                        mImageView.setImageResource(R.drawable.ic_image_error);
                        showError(e);

                        /*mImageView.setVisibility(View.GONE);

                        showImageError(getString(R.string.error_displaying_image, ExceptionUtils.getErrorMessage(e)),
                                R.string.try_again,
                                R.drawable.ic_refresh,
                                () -> mImageViewViewModel.reloadItem());*/
                    }
                });
    }


    private void showProgressBar() {
        mProgressBar.setVisibility(View.VISIBLE);
    }

    private void hideProgressBar() {
        mProgressBar.setVisibility(View.GONE);
    }

    private void showError(CloudItem cloudItem) {
        hideProgressBar();
        mErrorMessageView.setText(cloudItem.getImageError());
        mErrorMessageView.setVisibility(View.VISIBLE);
    }

    private void showError(@StringRes int stringRes) {
        hideProgressBar();
        mErrorMessageView.setText(stringRes);
    }

    private void showError(Exception e) {
        hideProgressBar();
        mErrorMessageView.setText(ExceptionUtils.getErrorMessage(e));
        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
    }

    private void hideError() {
        mErrorMessageView.setText("");
        mErrorMessageView.setVisibility(View.GONE);
    }

}
