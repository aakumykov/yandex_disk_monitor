package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public abstract class PreviewViewHolder extends BasicViewHolder {

    private static final String TAG = PreviewViewHolder.class.getSimpleName();

    public PreviewViewHolder(@NonNull View itemView,
                             @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
    }

    public abstract ImageView getPreviewView();

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        displayPreview();
    }


    protected void displayPreview() {

        final CloudItem cloudItem = getCurrentItem();
        final String previewFilePath = cloudItem.getPreviewFilePath();

        if (cloudItem.isPreviewFailed()) {
            showPreviewError(cloudItem.getPreviewError());
        }
        else if (null == previewFilePath) {
            showPreviewError(getString(R.string.ERROR_no_preview_file_path));
        }
        else {
            Picasso.get().load(new File(previewFilePath))
                    .noFade()
                    .into(getPreviewView(), new Callback() {
                        @Override
                        public void onSuccess() {
                            showView(getPreviewView());
                        }

                        @Override
                        public void onError(Exception e) {
                            showPreviewError(ExceptionUtils.getErrorMessage(e));
                            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                        }
                    });
        }
    }

    private void showPreviewError(String errorMsg) {
        // TODO: сделать логичнее
        getPreviewView().setImageResource(R.drawable.ic_image_error);
        showView(getPreviewView());

        // TODO: сделать логичнее
        showErrorMessage(errorMsg);
    }
}
