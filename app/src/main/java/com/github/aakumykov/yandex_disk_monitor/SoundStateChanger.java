package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class SoundStateChanger {

    private final SoundFileStateDAO mSoundFileStateDAO;

    public SoundStateChanger(SoundFileStateDAO soundFileStateDAO) {
        mSoundFileStateDAO = soundFileStateDAO;
    }

    public void setSoundState(CloudItem cloudItem, SoundFileState soundFileState) {
        mSoundFileStateDAO.updateSoundFileState(cloudItem.id, soundFileState);
    }
}
