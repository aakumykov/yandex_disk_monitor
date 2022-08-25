package com.github.aakumykov.yandex_disk_monitor.cloud_items.cloud_item_reciclerview;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;

public class CloudItemViewHolder extends RecyclerView.ViewHolder {

    public final ImageView imageView;
    @Nullable private final TextView mFileNameView;

    public CloudItemViewHolder(@NonNull View itemView) {
        super(itemView);
        this.imageView = itemView.findViewById(R.id.imageView);
        mFileNameView = itemView.findViewById(R.id.fileNameView);
    }

    public void setFileName(String fileName) {
        if (null != mFileNameView)
            mFileNameView.setText(fileName);
    }
}
