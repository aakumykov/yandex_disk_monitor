package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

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
    private final ImageView mPreviewView;
    // TODO: вынести в родителя
    private final TextView mErrorMessageView;

    public PreviewViewHolder(@NonNull View itemView,
                             @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
        mErrorMessageView = itemView.findViewById(R.id.errorMessageView);
    }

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
                    .into(mPreviewView, new Callback() {
                        @Override
                        public void onSuccess() {}

                        @Override
                        public void onError(Exception e) {
                            showPreviewError(ExceptionUtils.getErrorMessage(e));
                            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                        }
                    });
        }
    }

    private void showPreviewError(String errorMsg) {
        mPreviewView.setImageResource(R.drawable.ic_image_error);
        showView(mPreviewView);
        mErrorMessageView.setText(errorMsg);
    }
}
