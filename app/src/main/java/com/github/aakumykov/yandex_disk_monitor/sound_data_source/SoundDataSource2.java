package com.github.aakumykov.yandex_disk_monitor.sound_data_source;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;

public interface SoundDataSource2 {
    void putSoundFile(File sourceFile, CloudItem targetCloudItem) throws SoundDataSourceException;
    void deleteSoundFile(CloudItem targetCloudItem) throws SoundDataSourceException;
    boolean hasSoundFile(CloudItem targetCloudItem);

    class SoundDataSourceException extends Exception {
        public SoundDataSourceException(String message) {
            super(message);
        }
    }
}
