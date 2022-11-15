package com.github.aakumykov.yandex_disk_monitor.recording;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;

import java.io.File;

public class RecordDirHelper {

    public static boolean audioRecordDirExists(Context context) {
        return audioRecordDir(context).exists();
    }

    public static boolean prepareDirs(Context context) {
        return audioRecordDir(context).mkdir();
    }

    private static File audioRecordDir(Context context) {
        return new File(context.getCacheDir(), DirsConfig.AUDIO_DIR_NAME);
    }

    public static File getRecordDir(Context context) {
        return audioRecordDir(context);
    }
}
