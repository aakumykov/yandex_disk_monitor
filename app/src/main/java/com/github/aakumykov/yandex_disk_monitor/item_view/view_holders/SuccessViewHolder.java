package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayerSubscriptionHelper;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class SuccessViewHolder extends PreviewViewHolder {

    private final CommentPlayer mCommentPlayer;
    private final CommentPlayerSubscriptionHelper mCommentPlayerSubscriptionHelper;

    public SuccessViewHolder(@NonNull View itemView,
                             @NonNull ItemClickCallback itemClickCallback,
                             @NonNull CommentPlayer commentPlayer,
                             @NonNull CommentPlayerSubscriptionHelper commentPlayerSubscriptionHelper) {
        super(itemView, itemClickCallback);
        mCommentPlayer = commentPlayer;
        mCommentPlayerSubscriptionHelper = commentPlayerSubscriptionHelper;
    }

    protected abstract View getPrimaryPlayerButton();
    protected abstract View getSecondaryPlayerButton();

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);

        mCommentPlayerSubscriptionHelper.subscribePlayerToSoundFileState(cloudItem);

        getPrimaryPlayerButton().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCommentPlayer.playOrPause(cloudItem);
            }
        });

        getSecondaryPlayerButton().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCommentPlayer.stop();
            }
        });
    }
}
