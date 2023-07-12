package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

public class ImageSuccessViewHolder extends BasicViewHolder {

    private final ImageView mImageView;

    public ImageSuccessViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
        mImageView = findView(R.id.imageView);
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);

        Picasso.get().load(cloudItem.getPreviewFilePath()).into(mImageView, new Callback() {
            @Override
            public void onSuccess() {

            }

            @Override
            public void onError(Exception e) {
                // TODO: как сообщать об ошибке?
            }
        });
    }
}
