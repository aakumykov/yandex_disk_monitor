package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.ItemInputEvent;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.ItemClickCallback;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import org.greenrobot.eventbus.EventBus;

import java.io.File;

import javax.annotation.Nullable;

public class SphericalImageViewHolder extends ItemViewHolder {

    private static final String TAG = SphericalImageViewHolder.class.getSimpleName();
    private static final long PROGRESS_BAR_DISPLAY_TIME_MS = 5000L;
    private final ItemClickCallback mItemClickCallback;
    private final ImageView mPreviewView;
    private final View mPanoIcon;
    private final View mProgressBar;
    @Nullable private CloudItem mCloudItem;

    public SphericalImageViewHolder(@NonNull View itemView,
                                    @NonNull ViewHolderCallback callback,
                                    @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, callback);

        mItemClickCallback = itemClickCallback;

        mPreviewView = itemView.findViewById(R.id.previewView);

        mPanoIcon = itemView.findViewById(R.id.panoIcon);
        mProgressBar = itemView.findViewById(R.id.progressBar);

        mPanoIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mCloudItem) {
                    temporaryDisplayProgressBar();
                    EventBus.getDefault().post(new ItemInputEvent.PanoramaViewRequest(mCloudItem));
                }
                else
                    Log.e(TAG, "CloudItem is null. You must call fill() method first.");
            }
        });
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
        mCloudItem = cloudItem;
        displayPreview(cloudItem.getPreviewFilePath());
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {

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

    private void temporaryDisplayProgressBar() {
        mPanoIcon.setVisibility(View.GONE);
        mProgressBar.setVisibility(View.VISIBLE);

        mPanoIcon.postDelayed(new Runnable() {
            @Override
            public void run() {
                mPanoIcon.setVisibility(View.VISIBLE);
                mProgressBar.setVisibility(View.GONE);
            }
        }, PROGRESS_BAR_DISPLAY_TIME_MS);
    }
}
