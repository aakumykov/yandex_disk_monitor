package com.github.aakumykov.yandex_disk_monitor.comment_player;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import com.github.aakumykov.player_service.SoundPlayer;

public class SoundPlayerWrapper {

    private SoundPlayer mSoundPlayer;

    public SoundPlayer getSoundPlayer() {
        assert null != mSoundPlayer;
        return mSoundPlayer;
    }

    public void setSoundPlayer(SoundPlayer soundPlayer) {
        checkNotNull(soundPlayer);
        mSoundPlayer = soundPlayer;
    }

    public void unsetSoundPlayer() {
        mSoundPlayer = null;
    }
}
