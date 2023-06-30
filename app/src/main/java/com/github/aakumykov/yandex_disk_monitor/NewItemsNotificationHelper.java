package com.github.aakumykov.yandex_disk_monitor;

import android.app.Activity;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.View;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.github.aakumykov.yandex_disk_monitor.config.IntentConstants;
import com.github.aakumykov.yandex_disk_monitor.config_system.NotificationChennelsConfig;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.PluralTextMessage;
import com.github.aakumykov.yandex_disk_monitor.utils.HumanDateUtils;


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

    public void showNotification(Integer newItemsCount) {

        final TextMessage textMessage = new PluralTextMessage(R.plurals.new_elements, newItemsCount);

        String text = textMessage.getText(mContext);

        Notification notification = new NotificationCompat.Builder(
                mContext,
                NotificationChennelsConfig.UPDATES_CHECK_CHANNEL_ID
        )
        .setContentTitle(text + " (" + HumanDateUtils.currentTime() + ")")
        .setSmallIcon(R.drawable.ic_updates_check_success)
        .setUsesChronometer(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setContentIntent(createPendingIntent())
        .setAutoCancel(true)
        .build();

        displayNotification(notification);
    }

    private void displayNotification(Notification notification) {
        NotificationManagerCompat.from(mContext).notify(
                View.generateViewId(), notification);
    }

    private PendingIntent createPendingIntent() {

        final Intent intent = createNewItemsIntent();

        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        return PendingIntent.getActivity(
                mContext,
                IntentConstants.CODE_SHOW_NEW_ITEMS,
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

    private Intent createNewItemsIntent() {
        Intent intent = new Intent(mContext, mPendingIntentActivityClass);
        intent.setAction(IntentConstants.ACTION_SHOW_NEW_ITEMS);
        return intent;
    }
}
