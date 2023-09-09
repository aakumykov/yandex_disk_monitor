package com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment;

import androidx.lifecycle.LifecycleOwner;

import com.github.aakumykov.yandex_disk_monitor.comment_player_new.PlayerGUI;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.PlayerView;

import dagger.assisted.AssistedFactory;

@AssistedFactory
public interface PlayerGUIAssistedFactory {
    PlayerGUI create(PlayerView playerView, LifecycleOwner lifecycleOwner);
}
