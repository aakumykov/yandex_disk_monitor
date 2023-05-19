package com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class SoundStateChanger {

    private final SoundFileStateDAO mSoundFileStateDAO;

    public SoundStateChanger(SoundFileStateDAO soundFileStateDAO) {
        mSoundFileStateDAO = soundFileStateDAO;
    }

    public void setState(CloudItem cloudItem, SoundFileState soundFileState) {
        mSoundFileStateDAO.updateSoundFileState(cloudItem.id, soundFileState);
    }

    public void setErrorState(CloudItem cloudItem, Throwable error) {
        mSoundFileStateDAO.setSoundFileError(cloudItem.id, ExceptionUtils.getErrorMessage(error));
    }
}
