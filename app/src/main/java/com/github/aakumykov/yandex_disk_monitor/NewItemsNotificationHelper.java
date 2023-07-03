package com.github.aakumykov.yandex_disk_monitor;

import android.app.Activity;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.github.aakumykov.yandex_disk_monitor.config.NewItemsConstants;
import com.github.aakumykov.yandex_disk_monitor.config_system.NotificationChennelsConfig;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.PluralTextMessage;


public class NewItemsNotificationHelper {

    private static final int NOTIFICATION_ID = 10;
    private final Context mContext;
    private final Class<? extends Activity> mPendingIntentActivityClass;

    public NewItemsNotificationHelper(Context context,
                                      Class<? extends Activity> pendingIntentActivityClass) {
        mContext = context;
        mPendingIntentActivityClass = pendingIntentActivityClass;
    }

    public static NewItemsNotificationHelper create(Context context, Class<? extends Activity> pendingIntentActivityClass) {
        return new NewItemsNotificationHelper(context, pendingIntentActivityClass);
    }

    public void showNotification(final Integer newItemsCount, final String newItemsId) {

        final TextMessage textMessage = new PluralTextMessage(R.plurals.new_elements, newItemsCount);

        String text = textMessage.getText(mContext);

        Notification notification = new NotificationCompat.Builder(
                mContext,
                NotificationChennelsConfig.UPDATES_CHECK_CHANNEL_ID
        )
        .setContentTitle(text)
        .setSmallIcon(R.drawable.ic_updates_check_success)
//        .setUsesChronometer(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setContentIntent(createPendingIntent(newItemsId))
        .setAutoCancel(true)
        .build();

        displayNotification(notification);
    }

    private void displayNotification(Notification notification) {
        NotificationManagerCompat.from(mContext).notify(
                View.generateViewId(), notification);
    }

    private PendingIntent createPendingIntent(@NonNull final String newItemsId) {

        final Intent intent = createNewItemsIntent(newItemsId);

        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        return PendingIntent.getActivity(
                mContext,
                NewItemsConstants.CODE_SHOW_NEW_ITEMS,
                intent,
                pendingIntentFlags()
        );
    }

    private int pendingIntentFlags() {
        int flag = PendingIntent.FLAG_CANCEL_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            flag |= PendingIntent.FLAG_IMMUTABLE;
        return flag;
    }

    private Intent createNewItemsIntent(@NonNull final String newItemsId) {
        Intent intent = new Intent(mContext, mPendingIntentActivityClass);
        intent.setAction(NewItemsConstants.ACTION_SHOW_NEW_ITEMS);
        intent.putExtra(NewItemsConstants.KEY_NEW_ITEMS_ID, newItemsId);
        return intent;
    }
}
