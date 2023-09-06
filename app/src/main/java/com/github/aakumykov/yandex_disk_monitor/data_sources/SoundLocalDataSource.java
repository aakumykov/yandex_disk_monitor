package com.github.aakumykov.yandex_disk_monitor.data_sources;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.FilesystemConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;

public class SoundLocalDataSource {

    private static final String TAG = SoundLocalDataSource.class.getSimpleName();
    private final File mTempSoundDirectory;
//    private final File mPersistentSoundDirectory;


    public SoundLocalDataSource(@NonNull Context appContext) {

        mTempSoundDirectory = new File(appContext.getCacheDir(), DirsConfig.SOUND_DIR_NAME);
//        mPersistentSoundDirectory = new File(appContext.getFilesDir(), DirsConfig.SOUND_DIR_NAME);

        if (!mTempSoundDirectory.exists() && !mTempSoundDirectory.mkdirs())
            Log.e(TAG, "Ошабка создания каталога '"+mTempSoundDirectory+"'");

//        if (!mPersistentSoundDirectory.exists() && !mPersistentSoundDirectory.mkdirs())
//            Log.e(TAG, "Ошабка создания каталога '"+mPersistentSoundDirectory+"'");
    }


    public File tempFileFor(String cloudItemId) {
        return new File(mTempSoundDirectory, fileNameForId(cloudItemId));
    }

    /*public File persistentFileFor(String cloudItemId) {
        return new File(mPersistentSoundDirectory, fileNameForId(cloudItemId));
    }*/

    public void putSoundFile(File sourceFile, File destinationFile) throws IOException {
        if (!sourceFile.renameTo(destinationFile))
            throw new IOException("Исходный файл ("+sourceFile.getAbsolutePath()+") " +
                    "не перемещён (точнее, переименован) в файл назначения ("+destinationFile.getAbsolutePath()+").");
    }

//    @Nullable
    public File getSoundFile(String cloudItemId) {
        final File file = new File(mTempSoundDirectory, fileNameForId(cloudItemId));
//        if (file.exists())
            return file;
//        else {
//            Log.e(TAG, "Файл не найден: "+file.getAbsolutePath()+" (cloudItemId: "+cloudItemId+")");
//            return null;
//        }
    }

    public static String fileNameForId(String cloudItemId) {
        return cloudItemId + FilesystemConfig.EXTENSION_SEPERATOR + RecorderConfig.FILE_EXTENSION;
    }

    public boolean hasFileFor(@NotNull CloudItem cloudItem) {
        return false;
    }
}
