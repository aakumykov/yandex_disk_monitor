package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.view.View;
import android.widget.TextView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ErrorViewHolder extends CloudItemViewHolder {

    private final TextView mErrorView;

    public ErrorViewHolder(View view) {
        super(view);
        mErrorView = view.findViewById(R.id.errorView);
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
        mErrorView.setText(cloudItem.getImageError());
    }
}
