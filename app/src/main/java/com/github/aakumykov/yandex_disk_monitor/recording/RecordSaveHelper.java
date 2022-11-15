package com.github.aakumykov.yandex_disk_monitor.recording;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.SoundStateRepository;

public class RecordSaveHelper {

    private static RecordSaveHelper sOurInstance;
    private final SoundStateRepository mSoundStateRepository;

    public static RecordSaveHelper getInstance(SoundStateRepository soundStateRepository) {
        if (null == sOurInstance)
            sOurInstance = new RecordSaveHelper(soundStateRepository);
        return sOurInstance;
    }

    private RecordSaveHelper(SoundStateRepository soundStateRepository) {
        mSoundStateRepository = soundStateRepository;
    }


    public void setIsRecordingNow(CloudItem cloudItem) {
        mSoundStateRepository.setSoundState(cloudItem, SoundState.RECORDING_NOW);
    }

    public void setRecordFinished(CloudItem cloudItem) {
        mSoundStateRepository.setSoundState(cloudItem, SoundState.IDLE);
    }

    public void setRecordError(CloudItem cloudItem, String errorMsg) {
        mSoundStateRepository.setSoundState(cloudItem, SoundState.RECORDING_ERROR);
    }


    public void saveRecordToCloud(CloudItem cloudItem, String filePath) {

    }
}
