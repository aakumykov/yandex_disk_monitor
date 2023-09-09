package com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import dagger.assisted.Assisted;
import dagger.assisted.AssistedInject;

public class SoundLocalFileNameGenerator implements FileNameGenerator {

    private final String mSoundFileExtension;

    @AssistedInject
    public SoundLocalFileNameGenerator(@Assisted String soundFileExtension) {
        mSoundFileExtension = soundFileExtension;
    }

    @Override
    public String fileNameFor(CloudItem cloudItem) {
        return fileNameFromId(cloudItem.id);
    }

    @Override
    public String fileNameFromId(String itemId) {
        return itemId + "." + mSoundFileExtension;
    }
}
