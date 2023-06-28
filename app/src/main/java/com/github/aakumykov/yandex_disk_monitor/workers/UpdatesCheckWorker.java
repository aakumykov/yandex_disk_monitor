package com.github.aakumykov.yandex_disk_monitor.workers;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.RxWorker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.activities.OldMainActivity;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.config.NotificationsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RequestCodes;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.PluralTextMessage;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.github.aakumykov.yandex_disk_monitor.utils.HumanDateUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

public class UpdatesCheckWorker extends RxWorker {

    public static final String TAG = UpdatesCheckWorker.class.getSimpleName();
    public static final String KEY_NEW_ITEMS_NAME_LIST = "NEW_ITEMS_NAME_LIST";
    private static final int SUCCESS_NOTIFICATION_ID = 10;
    private final UpdatesFetcher mUpdatesFetcher;


    public UpdatesCheckWorker(@NonNull Context appContext, @NonNull WorkerParameters workerParams) {
        super(appContext, workerParams);

        AppPreferences appPreferences = App.getAppComponentStatic().getAppPreferences();
        CloudItemRepository cloudItemRepository = CloudItemRepository.getInstance(getApplicationContext());
        YandexDiskCloudAdapter yandexDiskCloudAdapter = new YandexDiskCloudAdapter();
        mUpdatesFetcher = new UpdatesFetcher(appPreferences, cloudItemRepository, yandexDiskCloudAdapter);
//        mUpdatesFetcher = App.getAppComponentStatic().getUpdatesFetcher();
    }

    @NonNull @Override
    public Single<Result> createWork() {

        return mUpdatesFetcher.fetchNewPhotoWithNames()
                .doOnError(e -> {
                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                })
                .flatMap(new Function<List<String>, SingleSource<? extends Result>>() {
                    @Override
                    public SingleSource<? extends Result> apply(List<String> itemsNameList) throws Exception {

                        if (itemsNameList.size() > 0)
                            showSuccessNotification(itemsNameList);

                        return Single.just(Result.success());
                    }
                });

    }


    private void showSuccessNotification(List<String> itemsNameList) {

        final TextMessage textMessage = new PluralTextMessage(R.plurals.new_elements, itemsNameList.size());

        String text = textMessage.getText(getApplicationContext());

        Notification notification = new NotificationCompat.Builder(getApplicationContext(), NotificationsConfig.UPDATES_CHECK_CHANNEL_ID)
                .setContentTitle(text + " (" + HumanDateUtils.currentTime() + ")")
                .setSmallIcon(R.drawable.ic_updates_check_success)
                .setUsesChronometer(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(createPendingIntent(itemsNameList))
                .setAutoCancel(true)
                .build();

        displayNotification(SUCCESS_NOTIFICATION_ID, notification);
    }

    private void showErrorNotification(TextMessage textMessage, String errorDetails) {

        String text = textMessage.getText(getApplicationContext());

        final int id = textMessage.hashCode();

        Notification notification = new NotificationCompat.Builder(getApplicationContext(), NotificationsConfig.UPDATES_CHECK_CHANNEL_ID)
                .setContentTitle(text + " (" + HumanDateUtils.currentTime() + ")")
                .setContentText(errorDetails)
                .setSmallIcon(R.drawable.ic_updates_check_error)
                .setStyle(new NotificationCompat.BigTextStyle())
                .setUsesChronometer(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        displayNotification(id, notification);
    }

    private void displayNotification(int id, Notification notification) {
        NotificationManagerCompat.from(getApplicationContext()).notify(id, notification);
    }


    private PendingIntent createPendingIntent(List<String> itemsNameList) {

        final Intent intent = createNewItemsIntent(itemsNameList);

        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        return PendingIntent.getActivity(
                getApplicationContext(),
                RequestCodes.CODE_SHOW_NEW_ITEMS,
                intent,
                PendingIntent.FLAG_CANCEL_CURRENT
        );
    }

    private Intent createNewItemsIntent(List<String> itemNamesList) {
        Intent intent = new Intent(getApplicationContext(), OldMainActivity.class);
        intent.setAction(OldMainActivity.ACTION_SHOW_NEW_ITEMS);
        intent.putStringArrayListExtra(KEY_NEW_ITEMS_NAME_LIST, (ArrayList<String>) itemNamesList);
        return intent;
    }

}
