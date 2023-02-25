package com.github.aakumykov.yandex_disk_monitor.comment_player_service;

import android.app.Notification;
import android.content.Context;

import androidx.annotation.StringRes;
import androidx.core.app.NotificationCompat;

import com.github.aakumykov.sound_player_api.SoundItem;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class PlayerNotificationsFactory {

    private final Context mContext;
    private final String mChannelId;
    private final int mNotificationId;
    private final PlayerActionsFactory mPlayerActionsFactory;


    public PlayerNotificationsFactory(Context context,
                                      String channelId,
                                      int notificationId,
                                      PlayerActionsFactory playerActionsFactory) {
        mContext = context;
        mChannelId = channelId;
        mNotificationId = notificationId;
        mPlayerActionsFactory = playerActionsFactory;
    }

    public Notification playingNotification(SoundItem soundItem) {
        return notificationBuilder()
                .setSmallIcon(R.drawable.ic_player_play)
                .setContentText(soundItem.getTitle())
//                .setSubText(string(R.string.player_state_playing))
                .addAction(mPlayerActionsFactory.skipPrevAction())
                .addAction(mPlayerActionsFactory.pauseAction())
                .addAction(mPlayerActionsFactory.skipNextAction())
                .addAction(mPlayerActionsFactory.stopAction())
                .setStyle(
                        new androidx.media.app.NotificationCompat.MediaStyle()
                                .setShowActionsInCompactView(0,1,2)
                )
                .build();
    }

    public Notification pausedNotification(SoundItem soundItem) {
        return notificationBuilder()
                .setSmallIcon(R.drawable.ic_player_pause)
                .setContentText(soundItem.getTitle())
//                .setSubText(string(R.string.player_state_pause))
                .addAction(mPlayerActionsFactory.skipPrevAction())
                .addAction(mPlayerActionsFactory.playAction())
                .addAction(mPlayerActionsFactory.skipNextAction())
                .addAction(mPlayerActionsFactory.stopAction())
                .setStyle(
                        new androidx.media.app.NotificationCompat.MediaStyle()
                                .setShowActionsInCompactView(0,1,2)
                )
                .build();
    }

    public Notification errorNotification(Throwable throwable) {
        return notificationBuilder()
                .setSmallIcon(R.drawable.ic_player_error)
                .setContentTitle(string(R.string.error))
                .setContentText(ExceptionUtils.getErrorMessage(throwable))
                .setStyle(new NotificationCompat.BigTextStyle())
                .build();
    }


    private NotificationCompat.Builder notificationBuilder() {
        return new NotificationCompat.Builder(mContext, mChannelId);
    }

    private String string(@StringRes int strRes) {
        return null;
    }
}
