package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ImageErrorViewHolder extends ErrorViewHolder {

//    private final TextView mErrorMessageView;

    public ImageErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);

//        mErrorMessageView = findView(R.id.errorMessageView);

        /*final Button retryButton = findView(R.id.retryButton);
        if (null != retryButton)
            retryButton.setOnClickListener(v -> reloadImage());*/
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);
//        mErrorMessageView.setText(cloudItem.getImageError());
    }

    private void reloadImage() {

    }
}
