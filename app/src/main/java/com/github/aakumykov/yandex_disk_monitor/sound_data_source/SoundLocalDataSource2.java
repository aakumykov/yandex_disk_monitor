package com.github.aakumykov.yandex_disk_monitor.sound_data_source;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator.FileNameGenerator;

import java.io.File;

public class SoundLocalDataSource2 implements SoundDataSource2 {

    private final FileNameGenerator mFileNameGenerator;
    private final File mRootDir;

    public SoundLocalDataSource2(File rootDir, FileNameGenerator fileNameGenerator) {
        mRootDir = rootDir;
        mFileNameGenerator = fileNameGenerator;
    }


    @Override
    public void putSoundFile(File sourceFile, CloudItem targetCloudItem) throws SoundDataSourceException {
        final File targetFile = fileFor(targetCloudItem);

        if (!sourceFile.renameTo(targetFile))
            throw new SoundDataSourceException("Ошибка переименования файла из "+
                    absFileNameForLog(sourceFile)+" в "+ absFileNameForLog(targetFile));
    }

    @Override
    public File getSoundFile(CloudItem targetCloudItem) throws SoundDataSourceException {
        final File file = fileFor(targetCloudItem);
        if (file.exists())
            return file;
        else
            throw new SoundDataSourceException("Файл не найден: "+absFileNameForLog(file));
    }

    @Override
    public void deleteSoundFile(CloudItem targetCloudItem) throws SoundDataSourceException {
        final File file = fileFor(targetCloudItem);
        if (!file.delete())
            throw new SoundDataSourceException("Ошибка удаления файла "+absFileNameForLog(file));
    }


    private File fileFor(CloudItem cloudItem) {
        return new File(mRootDir, mFileNameGenerator.fileNameFor(cloudItem));
    }

    private String absFileNameForLog(File file) {
        return "'"+file.getAbsolutePath()+"'";
    }
}
