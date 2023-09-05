package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.image;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

public class ImageErrorViewHolder extends ErrorViewHolder {

    public ImageErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                                CloudItemRepository cloudItemRepository) {
        super(itemView, itemClickCallback, cloudItemRepository);
    }

    @Override
    protected String errorDetails() {
        return getCurrentItem().getImageError();
    }

    @Override
    protected void retryAction() {
        reloadImage();
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {

    }

    private void reloadImage() {
        final CloudItem cloudItem = getCurrentItem();
        if (null != cloudItem)
            mCloudItemRepository.resetItemState(cloudItem);
    }
}
