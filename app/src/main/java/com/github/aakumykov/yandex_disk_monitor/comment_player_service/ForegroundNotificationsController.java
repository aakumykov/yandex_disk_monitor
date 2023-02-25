package com.github.aakumykov.yandex_disk_monitor.comment_player_service;

import android.app.Notification;
import android.app.Service;

import androidx.annotation.IdRes;

public class ForegroundNotificationsController {

    @IdRes private final int mNotificationId;
    private Service mService;

    public ForegroundNotificationsController(int notificationId, Service service) {
        mNotificationId = notificationId;
        mService = service;
    }

    public void release() {
        mService = null;
    }

    public void showNotification(Notification notification) {
        showForegroundNotification(notification);
    }

    public void updateForegroundNotification(Notification notification) {
        showForegroundNotification(notification);
    }

    public void hideNotification() {
        hideForegroundNotification();
    }

    private void showForegroundNotification(Notification notification) {
        mService.startForeground(mNotificationId, notification);
    }

    private void hideForegroundNotification() {
        mService.stopForeground(true);
    }
}
