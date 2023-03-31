package com.github.aakumykov.yandex_disk_monitor.page_content_processor;

import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ImageViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerRecyclerView;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.Random;

public class ImagePageProcessor extends PageContentProcessor {

    private static final String TAG = ImagePageProcessor.class.getSimpleName();
    private ImageViewHolder mIageViewHolder;

    @Override
    public void preparePage(@NonNull PagerRecyclerView.Page page) {

        final CloudItem cloudItem = page.cloudItem;
        mIageViewHolder = (ImageViewHolder) page.itemViewHolder;

        /*final*/ String imageFilePath = cloudItem.getImageFilePath();

        if (new Random().nextBoolean())
            imageFilePath = null;

        if (null == imageFilePath) {
            showImageError("ImageFilePath is null");
            return;
        }

        final File imageFile = new File(imageFilePath);
        final Uri imageUri = Uri.fromFile(imageFile);

        Picasso.get().load(imageUri)
                .error(R.drawable.ic_image_error)
                .into(mIageViewHolder.getImageView(), new Callback() {
                    @Override
                    public void onSuccess() {
                        mIageViewHolder.hideError();
                    }

                    @Override
                    public void onError(Exception e) {
                        showImageError(ExceptionUtils.getErrorMessage(e));
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }

    private void showImageError(String errorMsg) {
        mIageViewHolder.getImageView().setImageResource(R.drawable.ic_image_error);
        mIageViewHolder.showError(errorMsg);
    }

    @Override
    public void releasePage(@NonNull PagerRecyclerView.Page page) {

    }
}
