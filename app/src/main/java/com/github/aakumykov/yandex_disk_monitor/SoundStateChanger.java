package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.room.SoundFileDAO;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class SoundStateChanger {

    private final SoundFileDAO mSoundFileDAO;

    public SoundStateChanger(SoundFileDAO soundFileDAO) {
        mSoundFileDAO = soundFileDAO;
    }

    public void setState(CloudItem cloudItem, SoundFileState soundFileState) {
        mSoundFileDAO.updateSoundFileState(cloudItem.id, soundFileState);
    }

    public void setErrorState(CloudItem cloudItem, Throwable error) {
        mSoundFileDAO.setSoundFileError(cloudItem.id, ExceptionUtils.getErrorMessage(error));
    }
}
