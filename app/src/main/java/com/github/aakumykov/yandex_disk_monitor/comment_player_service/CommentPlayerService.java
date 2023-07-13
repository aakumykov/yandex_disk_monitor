package com.github.aakumykov.yandex_disk_monitor.comment_player_service;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.sound_player_api.PlayerState;
import com.github.aakumykov.sound_player_api.SoundItem;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.config_system.NotificationChennelsConfig;

/**
 * Содержит в себе CommentPlayer и, реагируя на изменения его статуса,
 * показывает или скрывает уведомление службы переднего плана (foreground service notification).
 */
public class CommentPlayerService extends Service {

    private static final String TAG = CommentPlayerService.class.getSimpleName();
    private CommentPlayer mCommentPlayer;

    private @Nullable CommentPlayerServiceBinder mServiceBinder;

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
                NotificationChennelsConfig.PLAYER_CHANNEL_ID,
                playerActionsFactory);

        mCommentPlayer = App.getAppComponentStatic().getCommentPlayer();

        mPlayerNotificationsController = new PlayerNotificationsController(NotificationManagerCompat.from(this),
                R.id.player_notification_id, mPlayerNotificationsFactory);

        mForegroundNotificationsController = new ForegroundNotificationsController(R.id.player_notification_id,this);

        mPlayerState = mCommentPlayer.getPlayerState();
        mPlayerStateObserver = (Observer<PlayerState>) this::onNewPlayerState;
        mPlayerState.observeForever(mPlayerStateObserver);

        NotificationChannelHelper.createNotificationChannel(this, NotificationChennelsConfig.PLAYER_CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_LOW, getString(R.string.player_notifications_channel_name),
                getString(R.string.player_notifications_channel_description));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mPlayerState.removeObserver(mPlayerStateObserver);
        if (null != mServiceBinder)
            mServiceBinder.release();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        final String action = intent.getAction();
        if (null == action) {
            Log.e(TAG, "Action from Intent is null");
            return START_NOT_STICKY;
        }

        switch (action) {
            case SoundPlayerConstants.ACTION_PLAY:
                mCommentPlayer.resume();
                break;

            case SoundPlayerConstants.ACTION_PAUSE:
                mCommentPlayer.pause();
                break;

            case SoundPlayerConstants.ACTION_STOP:
                mCommentPlayer.stop();
                break;

            case SoundPlayerConstants.ACTION_SKIP_NEXT:
                mCommentPlayer.skipToNext();
                break;

            case SoundPlayerConstants.ACTION_SKIP_PREV:
                mCommentPlayer.skipToPrev();
                break;

            default:
                return super.onStartCommand(intent, flags, startId);
        }

        return super.onStartCommand(intent, flags, startId);
    }

    @Nullable @Override
    public IBinder onBind(Intent intent) {
        if (null == mServiceBinder)
            mServiceBinder = new CommentPlayerServiceBinder(this);
        return mServiceBinder;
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
