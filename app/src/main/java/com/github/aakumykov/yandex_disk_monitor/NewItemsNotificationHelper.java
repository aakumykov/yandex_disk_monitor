package com.github.aakumykov.yandex_disk_monitor;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.github.aakumykov.yandex_disk_monitor.activities.OldMainActivity;
import com.github.aakumykov.yandex_disk_monitor.config.IntentConstants;
import com.github.aakumykov.yandex_disk_monitor.config_system.NotificationChennelsConfig;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.PluralTextMessage;
import com.github.aakumykov.yandex_disk_monitor.utils.HumanDateUtils;

// TODO: переделать в Объект
public class NewItemsNotificationHelper {

    private static final int NOTIFICATION_ID = 10;

    public static void showNotification(@NonNull Context context, Integer newItemsCount) {

        final TextMessage textMessage = new PluralTextMessage(R.plurals.new_elements, newItemsCount);

        String text = textMessage.getText(context);

        Notification notification = new NotificationCompat.Builder(
                context,
                NotificationChennelsConfig.UPDATES_CHECK_CHANNEL_ID
        )
        .setContentTitle(text + " (" + HumanDateUtils.currentTime() + ")")
        .setSmallIcon(R.drawable.ic_updates_check_success)
        .setUsesChronometer(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setContentIntent(createPendingIntent(context))
        .setAutoCancel(true)
        .build();

        displayNotification(context, notification);
    }

    private static void displayNotification(Context context, Notification notification) {
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification);
    }

    private static PendingIntent createPendingIntent(Context context) {

        final Intent intent = createNewItemsIntent(context);

        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        return PendingIntent.getActivity(context,
                IntentConstants.CODE_SHOW_NEW_ITEMS,
                intent, pendingIntentFlags());
    }

    private static int pendingIntentFlags() {
        int flag = PendingIntent.FLAG_CANCEL_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            flag |= PendingIntent.FLAG_IMMUTABLE;
        return flag;
    }

    private static Intent createNewItemsIntent(Context context) {
        Intent intent = new Intent(context, OldMainActivity.class);
        intent.setAction(IntentConstants.ACTION_SHOW_NEW_ITEMS);
        return intent;
    }
}
