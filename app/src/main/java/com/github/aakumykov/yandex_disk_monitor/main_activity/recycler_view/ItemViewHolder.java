package com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;

public class ItemViewHolder extends RecyclerView.ViewHolder {

    public final TextView titleView;
    public final ImageView imageView;

    public ItemViewHolder(@NonNull View itemView) {
        super(itemView);
        this.titleView = itemView.findViewById(R.id.titleView);
        this.imageView = itemView.findViewById(R.id.imageView);
    }
}
