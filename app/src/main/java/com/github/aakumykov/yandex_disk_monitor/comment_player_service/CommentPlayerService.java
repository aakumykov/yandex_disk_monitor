package com.github.aakumykov.yandex_disk_monitor.comment_player_service;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.sound_player_api.PlayerState;
import com.github.aakumykov.sound_player_api.SoundItem;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.config.NotificationsConfig;

/**
 * Содержит в себе CommentPlayer и, реагируя на изменения его статуса,
 * показывает или скрывает уведомление службы переднего плана (foreground service notification).
 */
public class CommentPlayerService extends Service {

    private CommentPlayer mCommentPlayer;

    private LiveData<PlayerState> mPlayerState;
    private Observer<? super PlayerState> mPlayerStateObserver;

    private PlayerNotificationsFactory mPlayerNotificationsFactory;
    private PlayerNotificationsController mPlayerNotificationsController;
    private ForegroundNotificationsController mForegroundNotificationsController;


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

        final PlayerActionsFactory playerActionsFactory = new PlayerActionsFactory(this, CommentPlayerService.class);

        mPlayerNotificationsFactory = new PlayerNotificationsFactory(
                this,
                NotificationsConfig.PLAYER_CHANNEL_ID,
                R.id.player_notification_id,
                playerActionsFactory);

        mCommentPlayer = App.getAppComponentStatic().getCommentPlayer();

        mPlayerNotificationsController = new PlayerNotificationsController(NotificationManagerCompat.from(this),
                R.id.player_notification_id, mPlayerNotificationsFactory);

        mForegroundNotificationsController = new ForegroundNotificationsController(R.id.player_notification_id,this);

        mPlayerState = mCommentPlayer.getPlayerState();
        mPlayerStateObserver = (Observer<PlayerState>) this::onNewPlayerState;
        mPlayerState.observeForever(mPlayerStateObserver);

        NotificationChannelHelper.createNotificationChannel(this, NotificationsConfig.PLAYER_CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_LOW, getString(R.string.player_notifications_channel_name),
                getString(R.string.player_notifications_channel_description));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mPlayerState.removeObserver(mPlayerStateObserver);
    }


    @Nullable @Override
    public IBinder onBind(Intent intent) {
        return new CommentPlayerServiceBinder(this);
    }


    public CommentPlayer getCommentPlayer() {
        return mCommentPlayer;
    }


    private void onNewPlayerState(PlayerState playerState) {

        final SoundItem soundItem = mCommentPlayer.getCurrentItem();

        switch (playerState) {
            case PLAYING:
            case RESUMED:
                mForegroundNotificationsController.showNotification(mPlayerNotificationsFactory.playingNotification(soundItem));
                break;

            case PAUSED:
                mForegroundNotificationsController.updateForegroundNotification(mPlayerNotificationsFactory.pausedNotification(soundItem));
                break;

            case ERROR:
                mForegroundNotificationsController.hideNotification();
                mPlayerNotificationsController.showErrorNotification(mCommentPlayer.getError());
                break;

            default:
                mForegroundNotificationsController.hideNotification();
                // TODO: stopSelf()
                break;
        }
    }
}
