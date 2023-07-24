package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player_new.DualPageExoPlayerNew;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.squareup.picasso.Picasso;

import java.io.File;

public class VideoSuccessViewHolder extends BasicViewHolder implements ExoPlayerViewHolder {

    private final ImageView mPreviewView;
    private final StyledPlayerView mPlayerView;
    private final DualPageExoPlayerNew mDualPageExoPlayerNew;

    public VideoSuccessViewHolder(@NonNull View itemView,
                                  @NonNull ItemClickCallback itemClickCallback,
                                  DualPageExoPlayerNew dualPageExoPlayerNew
    ) {
        super(itemView, itemClickCallback);

        mDualPageExoPlayerNew = dualPageExoPlayerNew;

        mPlayerView = itemView.findViewById(R.id.playerView);
        mPreviewView = itemView.findViewById(R.id.previewView);

//        itemView.findViewById(R.id.videoPlayIcon).setOnClickListener(v -> {
//            playCurrentItem();
//        });
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);
        hideVideoShowPreview(cloudItem);
    }

    @Override
    public StyledPlayerView getPlayerView() {
        return mPlayerView;
    }

    @Override
    public void hideVideoShowPreview(@NonNull CloudItem cloudItem) {
        hideView(mPlayerView);
        showView(mPreviewView);

        Picasso.get().load(new File(cloudItem.getPreviewFilePath()))
                .into(mPreviewView);
    }

    @Override
    public void showVideoHidePreview() {
//        hideView(mPreviewView);
//        showView(mPlayerView);
    }

    @Override
    public void showError(String errorMsg) {
        showToast(getString(R.string.error_with_details, errorMsg));
    }


}
