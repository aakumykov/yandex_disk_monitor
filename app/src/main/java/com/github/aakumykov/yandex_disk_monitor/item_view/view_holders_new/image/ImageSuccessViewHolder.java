package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ImageSuccessViewHolder extends BasicViewHolder {

    private static final String TAG = ImageSuccessViewHolder.class.getSimpleName();
    private final ImageView mImageView;

    public ImageSuccessViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
        mImageView = itemView.findViewById(R.id.imageView);
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);

//        Log.d(TAG, "fill(), cloudItem: " + cloudItem);

        final File imageFile = new File(cloudItem.getImageFilePath());

        Picasso.get().load(imageFile)
                .placeholder(R.drawable.ic_image_placeholder)
                .into(mImageView, new Callback() {
            @Override
            public void onSuccess() {
//                Log.d(TAG, "onSuccess() called");
            }

            @Override
            public void onError(Exception e) {
                // TODO: как сообщать об ошибке?
                Log.e(TAG, "onError: e", e);
            }
        });
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }
}
