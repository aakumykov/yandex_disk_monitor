package com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders;

import android.view.View;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.ViewHolderCallback;
import com.github.chrisbanes.photoview.PhotoView;
import com.squareup.picasso.Picasso;

import java.io.File;

public class SuccessViewHolder extends ItemViewHolder {

    private final PhotoView mImageView;

    public SuccessViewHolder(View view, ViewHolderCallback callback) {
        super(view, callback);
        mImageView = view.findViewById(R.id.imageView);
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);

        final String filePath = cloudItem.getImageFilePath();
        if (null == filePath) {
            mImageView.setImageResource(R.drawable.ic_image_error);
            return;
        }

        final File file = new File(filePath);
        Picasso.get().load(file)
                .error(R.drawable.ic_image_error)
                .into(mImageView);
    }
}
