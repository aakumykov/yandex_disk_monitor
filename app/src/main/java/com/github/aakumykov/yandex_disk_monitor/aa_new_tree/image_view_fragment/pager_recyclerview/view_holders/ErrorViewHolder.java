package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders.callbacks.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders.callbacks.ViewHolderCommand;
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
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
        mErrorView.setText(cloudItem.getImageError());
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {

    }
}
