package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.video;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

public class VideoErrorViewHolder extends ErrorViewHolder {

    public VideoErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                                CloudItemRepository cloudItemRepository) {
        super(itemView, itemClickCallback, cloudItemRepository);
    }

    @Override
    protected void retryAction() {
        mCloudItemRepository.resetItemState(getCurrentItem());
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {

    }

    @Override
    protected String errorDetails() {
        return getCurrentItem().getVideoFileError();
    }
}
