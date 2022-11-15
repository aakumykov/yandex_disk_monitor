package com.github.aakumykov.yandex_disk_monitor.recording;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;

public class RecordFileHelper {



    public static String getFileNameFor(CloudItem cloudItem) {
        return cloudItem.id + "." + RecorderConfig.AUDIO_RECORD_FILE_EXTENSION;
    }

    public static boolean audioRecordDirExists(Context context) {
        return audioRecordDir(context).exists();
    }

    public static boolean prepareDirs(Context context) {
        return audioRecordDir(context).mkdir();
    }

    public static File getRecordDir(Context context) {
        return audioRecordDir(context);
    }


    private static File audioRecordDir(Context context) {
        return new File(context.getCacheDir(), DirsConfig.AUDIO_DIR_NAME);
    }

}
