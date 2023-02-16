package com.github.aakumykov.yandex_disk_monitor.comment_player;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.github.aakumykov.sound_player_api.SoundItem;

import java.io.File;

public class SoundFile implements SoundItem {

    private final String mId;
    private final String mTitle;
    private final File mFile;

    public SoundFile(String id, String name, File file) {
        mId = id;
        mTitle = name;
        mFile = file;
    }

    @NonNull
    @Override
    public String getId() {
        return mId;
    }

    @Override
    public String getTitle() {
        return mTitle;
    }

    @Override
    public File getFile() {
        return mFile;
    }

    @NonNull
    @Override
    public Uri getFileUri() {
        return Uri.fromFile(mFile);
    }
}
