package com.github.aakumykov.yandex_disk_monitor.file_repository;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;

public class LocalFileRepository implements FileRepository {

    @NonNull
    private final File mRootDir;

    public LocalFileRepository(@NonNull File rootDir) {
        mRootDir = checkNotNull(rootDir);
    }


    @Override @Nullable
    public File putFile(@NonNull File sourceFile, @NonNull String targetFileName) throws Exception {
        File targetFile = fileInRepo(targetFileName);
        return (sourceFile.renameTo(targetFile)) ? targetFile : null;
    }

    @Nullable @Override
    public File getFile(@NonNull String fileName) {
        File file = fileInRepo(fileName);
        return file.exists() ? file : null;
    }

    @Override
    public boolean removeFile(@NonNull String fileName) throws IOException {
        return fileInRepo(fileName).delete();
    }

    @Override
    public void removeAllFiles() throws IOException, SecurityException {
        File[] files = mRootDir.listFiles();
        if (null != files)
            for (File oneFile : files)
                oneFile.delete();
    }

    @Override
    public File fileFor(String fileName) {
        return new File(mRootDir, fileName);
    }


    private File fileInRepo(@NonNull String fileName) {
        checkNotNull(fileName);
        return new File(mRootDir, fileName);
    }
}
