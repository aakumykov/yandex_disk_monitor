package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

public class ImageErrorViewHolder extends ErrorViewHolder {

    private final CloudItemRepository mCloudItemRepository;

    public ImageErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                                CloudItemRepository cloudItemRepository) {
        super(itemView, itemClickCallback);

        mCloudItemRepository = cloudItemRepository;

        final Button retryButton = itemView.findViewById(R.id.retryButton);
        retryButton.setOnClickListener(v -> reloadImage());
    }

    @Override
    protected String errorDetails() {
        return getCurrentItem().getImageError();
    }

    private void reloadImage() {
        final CloudItem cloudItem = getCurrentItem();
        if (null != cloudItem)
            mCloudItemRepository.resetItemState(cloudItem);
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }
}
