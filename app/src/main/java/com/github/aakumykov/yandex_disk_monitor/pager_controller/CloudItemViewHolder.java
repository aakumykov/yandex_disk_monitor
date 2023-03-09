package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class CloudItemViewHolder extends RecyclerView.ViewHolder {

    protected final TextView mNameView;

    public CloudItemViewHolder(@NonNull View itemView) {
        super(itemView);
        mNameView = itemView.findViewById(R.id.nameView);
    }

    @CallSuper
    public void fill(CloudItem cloudItem) {
        mNameView.setText(cloudItem.name);
    }

    /*{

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
    }*/
}
