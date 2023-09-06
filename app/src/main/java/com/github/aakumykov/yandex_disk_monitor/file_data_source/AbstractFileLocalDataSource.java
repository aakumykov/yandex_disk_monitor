package com.github.aakumykov.yandex_disk_monitor.file_data_source;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.FileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.DirHelper;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public abstract class AbstractFileLocalDataSource implements FileDataSource {

    protected final File mBaseDir;
    private final FileNameGenerator mFileNameGenerator;

    public AbstractFileLocalDataSource(File baseDir, FileNameGenerator fileNameGenerator) {
        mBaseDir = baseDir;
        mFileNameGenerator = fileNameGenerator;
    }


    @Override
    public boolean hasFileFor(@NotNull CloudItem cloudItem) {
        return fileFor(cloudItem).exists();
    }

    @Override
    public File putFile(@NonNull File sourceFile, @NonNull CloudItem targetCloudItem) throws IOException {
        DirHelper.createIfNotExists(mBaseDir);
        final File targetFile = fileFor(targetCloudItem);
        if (!sourceFile.renameTo(targetFile))
            throw new IOException("Error renaming file from '"+
                    fullFilePathForLog(sourceFile)+"' to '"+ fullFilePathForLog(targetFile)+"'");
        return targetFile;
    }

    @Override
    public File getFileFor(@NonNull CloudItem targetCloudItem) throws FileNotFoundException {
        final File file = fileFor(targetCloudItem);
        if (file.exists())
            return file;
        else
            throw new FileNotFoundException("Файл не найден: "+ fullFilePathForLog(file));
    }

    @Override
    public void deleteFile(@NonNull CloudItem targetCloudItem) throws IOException {
        final File file = fileFor(targetCloudItem);
        if (!file.delete())
            throw new IOException("Ошибка удаления файла "+ fullFilePathForLog(file));
    }


    protected File fileFor(CloudItem cloudItem) {
        return new File(mBaseDir, mFileNameGenerator.fileNameFor(cloudItem));
    }

    private String fullFilePathForLog(File file) {
        return "'"+file.getAbsolutePath()+"'";
    }
}
