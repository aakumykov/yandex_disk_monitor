package com.github.aakumykov.yandex_disk_monitor.comment_player_service;

import android.content.Context;

import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationChannelHelper {

    public static void createNotificationChannel(Context context,
                                                 String channelId, int channelImportance,
                                                 String channelName, String channelDescription
    ) {
        NotificationManagerCompat.from(context).createNotificationChannel(
                        buildNotificationChannel(channelId, channelImportance, channelName, channelDescription)
        );
    }

    private static NotificationChannelCompat buildNotificationChannel(String channelId, int channelImportance,
                                                                      String channelName, String channelDescription) {
        return new NotificationChannelCompat.Builder(channelId, channelImportance)
                .setImportance(channelImportance)
                .setName(channelName)
                .setDescription(channelDescription)
                .build();
    }
}
