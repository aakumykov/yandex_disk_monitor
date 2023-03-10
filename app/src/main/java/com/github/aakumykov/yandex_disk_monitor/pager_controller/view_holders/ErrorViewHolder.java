package com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.ViewHolderCommand;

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
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
        mErrorView.setText(cloudItem.getImageError());
    }
}
