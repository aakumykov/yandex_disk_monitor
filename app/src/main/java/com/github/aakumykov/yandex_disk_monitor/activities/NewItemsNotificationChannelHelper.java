package com.github.aakumykov.yandex_disk_monitor.activities;

import android.content.Context;

import androidx.annotation.StringRes;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationManagerCompat;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.config_system.NotificationChennelsConfig;

import org.checkerframework.checker.nullness.qual.NonNull;

public class NewItemsNotificationChannelHelper {

    public static void createNotificationChannel(@NonNull Context context) {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

//        if (null != notificationManager.getNotificationChannel(NotificationChennelsConfig.UPDATES_CHECK_CHANNEL_ID))
//        notificationManager.deleteNotificationChannel(NotificationChennelsConfig.UPDATES_CHECK_CHANNEL_ID);

        notificationManager.createNotificationChannel(notificationChannel(context));
    }

    private static NotificationChannelCompat notificationChannel(@NonNull Context context) {

        return new NotificationChannelCompat.Builder(
                NotificationChennelsConfig.UPDATES_CHECK_CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_LOW
        )
        .setName(string(context, R.string.NOTIFICATION_CHANNEL_updates_check_channel_name))
        .setDescription(string(context, R.string.NOTIFICATION_CHANNEL_updates_check_channel_description))
        .build();
    }

    private static String string(@NonNull Context context, @StringRes int strRes) {
        return context.getResources().getString(strRes);
    }
}
