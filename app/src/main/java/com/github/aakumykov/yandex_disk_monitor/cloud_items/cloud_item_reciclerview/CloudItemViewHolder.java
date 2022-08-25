package com.github.aakumykov.yandex_disk_monitor.cloud_items.cloud_item_reciclerview;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;

public class CloudItemViewHolder extends RecyclerView.ViewHolder {

    public final ImageView imageView;

    public CloudItemViewHolder(@NonNull View itemView) {
        super(itemView);
        this.imageView = itemView.findViewById(R.id.imageView);
    }
}
