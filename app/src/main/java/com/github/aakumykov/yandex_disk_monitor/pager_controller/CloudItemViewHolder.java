package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.squareup.picasso.Picasso;

import java.io.File;

public class CloudItemViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = CloudItemViewHolder.class.getSimpleName();
    private final ImageView mImageView;


    public CloudItemViewHolder(@NonNull View itemView) {
        super(itemView);
        mImageView = itemView.findViewById(R.id.imageView);
    }


    public void fill(CloudItem cloudItem) {

        final String filePath = cloudItem.getImageFilePath();
        if (null == filePath) {
            Log.e(TAG, "Отсутствует filePath в элементе с "+cloudItem.infoForLog());
            mImageView.setImageResource(R.drawable.ic_image_error);
            return;
        }

        final File imageFile = new File(filePath);

        Picasso.get().load(imageFile)
                .error(R.drawable.ic_image_error)
                .into(mImageView);
    }
}
