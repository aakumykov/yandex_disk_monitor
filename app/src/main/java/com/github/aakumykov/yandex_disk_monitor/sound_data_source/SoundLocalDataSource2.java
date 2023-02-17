package com.github.aakumykov.yandex_disk_monitor.sound_data_source;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator.FileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.utils.DirHelper;

import java.io.File;
import java.io.IOException;

public class SoundLocalDataSource2 implements SoundDataSource2 {

    private final FileNameGenerator mFileNameGenerator;
    private final File mSoundDir;

    public SoundLocalDataSource2(File soundDir, FileNameGenerator fileNameGenerator) {
        mSoundDir = soundDir;
        mFileNameGenerator = fileNameGenerator;
    }


    @Override
    public void putSoundFile(File sourceFile, CloudItem targetCloudItem) throws IOException {

        DirHelper.createIfNotExists(mSoundDir);

        final File targetFile = fileFor(targetCloudItem);
        if (!sourceFile.renameTo(targetFile))
            throw new IOException("Ошибка переименования файла из "+
                    absFileNameForLog(sourceFile)+" в "+ absFileNameForLog(targetFile));
    }

    @Override
    public File getSoundFile(CloudItem targetCloudItem) throws IOException {
        return getSoundFile(targetCloudItem.id);
    }

    @Override
    public File getSoundFile(String itemId) throws IOException {
        final File file = fileFor(itemId);
        if (file.exists())
            return file;
        else
            throw new IOException("Файл не найден: "+absFileNameForLog(file));
    }

    @Override
    public void deleteSoundFile(CloudItem targetCloudItem) throws IOException {
        final File file = fileFor(targetCloudItem);
        if (!file.delete())
            throw new IOException("Ошибка удаления файла "+absFileNameForLog(file));
    }


    private File fileFor(CloudItem cloudItem) {
        return new File(mSoundDir, mFileNameGenerator.fileNameFor(cloudItem));
    }

    private File fileFor(String itemId) {
        return new File(mSoundDir, mFileNameGenerator.fileNameFromId(itemId));
    }

    private String absFileNameForLog(File file) {
        return "'"+file.getAbsolutePath()+"'";
    }
}
