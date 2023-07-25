package com.github.aakumykov.yandex_disk_monitor.item_video_player;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import java.io.File;

public interface ItemVideoPlayer<PlayerType> {

    void play(final @NonNull VideoItem videoItem);
    void pause();
    void resume();
    void stop();

    boolean isPlayingNow();
    boolean isPlayingItem(final @NonNull VideoItem videoItem);

    PlayerType getPlayer();
    LiveData<State> getStateLiveData();
    @Nullable Exception getError();

    enum State {
        IDLE,
        BUSY,
        PLAYING,
        PAUSED,
        STOPPED,
        ERROR
    }

    class VideoItem {

        public final String id;
        public final String title;
        public final File file;

        public VideoItem(String id, String title, File file) {
            this.id = id;
            this.title = title;
            this.file = file;
        }
    }
}
