package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class SoundStateChanger {

    private final SoundStateDAO mSoundStateDAO;

    public SoundStateChanger(SoundStateDAO soundStateDAO) {
        mSoundStateDAO = soundStateDAO;
    }

    public void setSoundState(CloudItem cloudItem, SoundFileState soundFileState) {
        mSoundStateDAO.updateSoundState(cloudItem.id, soundFileState);
    }
}
