package com.github.aakumykov.yandex_disk_monitor.sound_data_source;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;
import java.io.IOException;

public interface SoundDataSource2 {
    void putSoundFile(File sourceFile, CloudItem targetCloudItem) throws IOException;
    File getSoundFile(CloudItem targetCloudItem) throws IOException;
    File getSoundFile(String itemId) throws IOException;
    void deleteSoundFile(CloudItem targetCloudItem) throws IOException;
}
