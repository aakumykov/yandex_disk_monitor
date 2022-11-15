package com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.room.SoundStateDAO;

public class SoundStateRepository {

    private static SoundStateRepository sOurInstance;
    private final SoundStateDAO mSoundStateDAO;


    public static SoundStateRepository getInstance(SoundStateDAO soundStateDAO) {
        if (null == sOurInstance)
            sOurInstance = new SoundStateRepository(soundStateDAO);
        return sOurInstance;
    }

    public SoundStateRepository(SoundStateDAO soundStateDAO) {
        mSoundStateDAO = soundStateDAO;
    }


    public void setSoundState(@NonNull CloudItem cloudItem, @NonNull SoundState soundState) {
        mSoundStateDAO.setSoundState(cloudItem.id, soundState.name());
    }
}
