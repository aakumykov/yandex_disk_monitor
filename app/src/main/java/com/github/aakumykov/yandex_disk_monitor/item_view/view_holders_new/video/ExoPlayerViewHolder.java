package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.android.exoplayer2.ui.StyledPlayerView;

public interface ExoPlayerViewHolder {

    StyledPlayerView getPlayerView();

    void showVideoHidePreview();
    void hideVideoShowPreview(@NonNull CloudItem cloudItem);

    void showError(String errorMsg);
}
