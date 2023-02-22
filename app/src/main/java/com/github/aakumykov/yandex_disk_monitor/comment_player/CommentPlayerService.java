package com.github.aakumykov.yandex_disk_monitor.comment_player;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.sound_player_service_444.SoundPlayerService;
import com.github.aakumykov.yandex_disk_monitor.App;

public class CommentPlayerService extends SoundPlayerService {

    private static final String TAG = CommentPlayerService.class.getSimpleName();
    private CommentPlayer mCommentPlayer;

    @Override
    public void onCreate() {
        super.onCreate();
        mCommentPlayer = App.getAppComponentStatic().getCommentPlayer();
        mCommentPlayer.setSoundPlayer(getSoundPlayer());
    }

    @Nullable @Override
    public IBinder onBind(Intent intent) {
        Log.d(TAG, "onBind()");
        return new CommentPlayerServiceBinder(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mCommentPlayer.unsetSoundPlayer();
    }

    // Статическия методы
    public static Intent intent(@NonNull Context context) {
        return new Intent(context, CommentPlayerService.class);
    }

    @Nullable
    public static CommentPlayerService getFromBinder(IBinder binder) {
        if (binder instanceof CommentPlayerServiceBinder)
            return ((CommentPlayerServiceBinder) binder).getCommentPlayerService();
        else
            return null;
    }

    public CommentPlayer getCommentPlayer() {
        return mCommentPlayer;
    }
}
