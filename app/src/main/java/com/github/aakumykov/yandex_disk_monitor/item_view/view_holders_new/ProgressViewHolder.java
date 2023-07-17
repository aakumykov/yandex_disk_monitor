package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ProgressViewHolder extends BasicViewHolder {

    private static final String TAG = ProgressViewHolder.class.getSimpleName();
    private final TextView mProgressMessageView;

    public ProgressViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
        mProgressMessageView = itemView.findViewById(R.id.progressMessage);

        final TextView fileNameView = itemView.findViewById(R.id.fileNameView);
        final TextView progressMessageView = itemView.findViewById(R.id.progressMessage);
        Log.d(TAG, "fileNameView: "+fileNameView);
        Log.d(TAG, "progressMessageView: "+progressMessageView);
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);

        if (null != mProgressMessageView)
            mProgressMessageView.setText(progressMessage());
    }

    protected abstract String progressMessage();
}
