package com.github.aakumykov.yandex_disk_monitor.comment_player_new;

import dagger.assisted.AssistedFactory;

@AssistedFactory
public interface CommentPlayerNewAssistedFactory {
    CommentPlayerNew create(PlayerGUI playerGUI, CommentPlayerStopController commentPlayerStopController);
}
