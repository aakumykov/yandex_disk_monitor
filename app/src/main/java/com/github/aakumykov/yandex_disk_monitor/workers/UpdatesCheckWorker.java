package com.github.aakumykov.yandex_disk_monitor.workers;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.preference.PreferenceManager;
import androidx.work.Data;
import androidx.work.RxWorker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.activities.StartActivity;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.config.NotificationsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RequestCodes;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.PluralTextMessage;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.github.aakumykov.yandex_disk_monitor.utils.HumanDateUtils;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.SharedAppPreferences;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

public class UpdatesCheckWorker extends RxWorker {

    public static final String EVENT_NEW_ITEMS = "ACTION_NEW_ITEMS";
    public static final String KEY_NEW_ITEMS_NAME_LIST = "NEW_ITEMS_NAME_LIST";
    public static final String UNIQUE_WORK_NAME = "CHECK_UPDATES_WORK";
    private static final int SUCCESS_NOTIFICATION_ID = 10;

    // TODO: внедрять зависимости
    public enum WorkState {
        IDLE,
        BUSY,
        SUCCESS,
        ERROR
    }

    public static final String TAG = UpdatesCheckWorker.class.getSimpleName();
    private static final String KEY_WORK_STATE = "WORK_STATE";
    private final UpdatesFetcher mUpdatesFetcher;


    public UpdatesCheckWorker(@NonNull Context appContext, @NonNull WorkerParameters workerParams) {
        super(appContext, workerParams);

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(appContext);
        AppPreferences appPreferences = new SharedAppPreferences(appContext.getResources(), sharedPreferences);
        CloudItemRepository cloudItemRepository = CloudItemRepository.getInstance(getApplicationContext());
        YandexDiskCloudAdapter yandexDiskCloudAdapter = new YandexDiskCloudAdapter();

        mUpdatesFetcher = new UpdatesFetcher(appPreferences, cloudItemRepository, yandexDiskCloudAdapter);

        setProgressAsync(progressData(WorkState.IDLE));
    }


    @NonNull @Override
    public Single<Result> createWork() {

        return mUpdatesFetcher.fetchNewPhotoWithNames()
                .doOnSubscribe(d -> {
                    setProgressAsync(progressData(WorkState.BUSY));
                })
                .doOnSuccess(arg -> {
                    setProgressAsync(progressData(WorkState.SUCCESS));
                })
                .doOnError(e -> {
                    setProgressAsync(progressData(WorkState.ERROR));

                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);

//                    showErrorNotification(new SimpleTextMessage(R.string.error_checking_updates),
//                            ExceptionUtils.getErrorMessage(e));
                })
                .flatMap(new Function<List<String>, SingleSource<? extends Result>>() {
                    @Override
                    public SingleSource<? extends Result> apply(List<String> itemsNameList) throws Exception {

                        final int count = itemsNameList.size();

                        if (count > 0) {
                            showSuccessNotification(itemsNameList);
                        }

                        final Data outputData = new Data.Builder()
                                .putInt(UpdatesFetcher.KEY_NEW_ITEMS_COUNT, count)
                                .build();

                        return Single.just(Result.success(outputData));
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


    private Data progressData(@NonNull WorkState workState) {
        return new Data.Builder().putString(KEY_WORK_STATE, workState.name()).build();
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
        Intent intent = new Intent(getApplicationContext(), StartActivity.class);
        intent.setAction(StartActivity.ACTION_SHOW_NEW_ITEMS);
        intent.putStringArrayListExtra(KEY_NEW_ITEMS_NAME_LIST, (ArrayList<String>) itemNamesList);
        return intent;
    }

}
