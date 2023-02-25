package com.github.aakumykov.yandex_disk_monitor.comment_player_service;

import androidx.core.app.NotificationManagerCompat;

import com.github.aakumykov.sound_player_api.SoundItem;

/**
 * Назначение класса - отображать/скрывать уведомления плеера.
 * Создавать канал уведомлений при первом запуске.
 */
public class PlayerNotificationsController {

    private final NotificationManagerCompat mNotificationManagerCompat;
    private final int mNotificationId;
    private final PlayerNotificationsFactory mPlayerNotificationsFactory;

    public PlayerNotificationsController(final NotificationManagerCompat notificationManagerCompat,
                                         final int notificationId,
                                         final PlayerNotificationsFactory playerNotificationsFactory
    ) {
        mNotificationManagerCompat = notificationManagerCompat;
        mNotificationId = notificationId;
        mPlayerNotificationsFactory = playerNotificationsFactory;
    }


    public void showPlayingNotification(SoundItem soundItem) {
        mNotificationManagerCompat.notify(mNotificationId, mPlayerNotificationsFactory.playingNotification(soundItem));
    }

    public void showPausedNotification(SoundItem soundItem) {
        mNotificationManagerCompat.notify(mNotificationId, mPlayerNotificationsFactory.pausedNotification(soundItem));
    }

    public void showErrorNotification(Throwable throwable) {
        mNotificationManagerCompat.notify(mNotificationId, mPlayerNotificationsFactory.errorNotification(throwable));
    }

    public void hideNotification() {
        mNotificationManagerCompat.cancel(mNotificationId);
    }


}
