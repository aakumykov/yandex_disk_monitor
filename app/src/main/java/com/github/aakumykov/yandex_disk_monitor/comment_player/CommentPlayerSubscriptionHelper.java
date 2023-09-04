package com.github.aakumykov.yandex_disk_monitor.comment_player;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.room.SoundFileDAO;

public class CommentPlayerSubscriptionHelper {

    // FIXME: переделать в репозиторий?
    private final SoundFileDAO mSoundFileDAO;
    private final CommentPlayerGUI mCommentPlayerGUI;
    private final LifecycleOwner mLifecycleOwner;

    public CommentPlayerSubscriptionHelper(SoundFileDAO soundFileDAO,
                                           CommentPlayerGUI commentPlayerGUI,
                                           LifecycleOwner lifecycleOwner) {
        mSoundFileDAO = soundFileDAO;
        mCommentPlayerGUI = commentPlayerGUI;
        mLifecycleOwner = lifecycleOwner;
    }

    public void subscribePlayerToSoundFileState(@NonNull CloudItem cloudItem) {
        mSoundFileDAO.getSoundFileState(cloudItem.id).observe(mLifecycleOwner, mCommentPlayerGUI::onSoundStateChanged);
    }
}
