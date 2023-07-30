package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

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
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);

        if (null != mProgressMessageView)
            mProgressMessageView.setText(progressMessage());
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }

    protected abstract String progressMessage();

    protected void hideProgressBar() {

    }
}
