package com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.ViewHolderCommand;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ErrorViewHolder extends ItemViewHolder {

    private final TextView mErrorView;
    private final Button mRetryButton;

    public ErrorViewHolder(View view, ViewHolderCallback callback) {
        super(view, callback);
        mErrorView = view.findViewById(R.id.errorView);
        mRetryButton = view.findViewById(R.id.retryButton);

        mRetryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendViewHolderCommand(ViewHolderCommand.RELOAD);
            }
        });
    }

    @Override
    public void setupWithCloudItem(CloudItem cloudItem) {
        super.setupWithCloudItem(cloudItem);
        mErrorView.setText(cloudItem.getImageError());
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {

    }
}
