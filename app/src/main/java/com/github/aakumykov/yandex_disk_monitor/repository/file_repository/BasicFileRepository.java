package com.github.aakumykov.yandex_disk_monitor.repository.file_repository;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;

public abstract class BasicFileRepository  {

    @NonNull
    private final File mRootDir;

    public BasicFileRepository(@NonNull File rootDir) {
        mRootDir = rootDir;
    }


    public File putFile(@NonNull File sourceFile, @NonNull String targetFileName) throws IOException {

        File targetFile = fileInRepo(targetFileName);

        if (!sourceFile.renameTo(targetFile)) {
            final String sourceFilePath = sourceFile.getAbsolutePath();
            final String targetFilePath = targetFile.getAbsolutePath();
            throw new IOException("Failed to rename file from '"+sourceFilePath+"' to '"+targetFilePath+"'");
        }

        return targetFile;
    }

    @Nullable
    public File getFile(@NonNull String fileName) {
        File file = fileInRepo(fileName);
        return file.exists() ? file : null;
    }

    public boolean removeFile(@NonNull String fileName) throws IOException {
        return fileInRepo(fileName).delete();
    }

    public void removeAllFiles() throws IOException, SecurityException {
        File[] files = mRootDir.listFiles();
        if (null != files)
            for (File oneFile : files)
                oneFile.delete();
    }

    public File fileFor(String fileName) {
        return new File(mRootDir, fileName);
    }


    private File fileInRepo(@NonNull String fileName) {
        checkNotNull(fileName);
        return new File(mRootDir, fileName);
    }

    public boolean hasFile(@NonNull String fileName) {
        checkNotNull(fileName);
        return fileFor(fileName).exists();
    }
}
