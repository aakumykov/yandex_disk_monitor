package com.github.aakumykov.yandex_disk_monitor.comment_player_service;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;

public class CommentPlayerService extends Service {

    private CommentPlayer mCommentPlayer;

    public static CommentPlayerService getFromBinder(IBinder binder) {
        if (!(binder instanceof CommentPlayerServiceBinder))
            throw new IllegalArgumentException("Argument (binder) is not instance of "+CommentPlayerServiceBinder.class.getSimpleName());
        return ((CommentPlayerServiceBinder) binder).getCommentPlayerService();
    }

    public static Intent intent(Context context) {
        return new Intent(context, CommentPlayerService.class);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mCommentPlayer = App.getAppComponentStatic().getCommentPlayer();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Nullable @Override
    public IBinder onBind(Intent intent) {
        return new CommentPlayerServiceBinder(this);
    }

    public CommentPlayer getCommentPlayer() {
        return mCommentPlayer;
    }
}
