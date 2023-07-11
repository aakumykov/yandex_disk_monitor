package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ErrorViewHolder extends ItemViewHolder {

    private final TextView mErrorView;

    public ErrorViewHolder(@NonNull View view, @NonNull ItemClickCallback itemClickCallback) {
        super(view, itemClickCallback);

        mErrorView = view.findViewById(R.id.errorView);

        view.findViewById(R.id.retryButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }

    @Override
    public void fillWithCloudItem(CloudItem cloudItem) {
        super.fillWithCloudItem(cloudItem);
        mErrorView.setText(cloudItem.getImageError());
    }

    @Override
    public void prepareForViewing(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void releaseFromViewing(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void release() {

    }
}
