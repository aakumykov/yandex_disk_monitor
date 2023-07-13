package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ImageErrorViewHolder extends ErrorViewHolder {

    private final TextView mImageErrorDetailsView;

    public ImageErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);

        mImageErrorDetailsView = findView(R.id.imageErrorDetails);

        final Button retryButton = findView(R.id.retryButton);
        retryButton.setOnClickListener(v -> reloadImage());
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);
        mImageErrorDetailsView.setText(cloudItem.getImageError());
    }

    private void reloadImage() {

    }
}
