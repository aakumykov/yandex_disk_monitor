package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.workers.YandexShareInfoWorker;

public class YandexDiskShareInfoHelperStarter {

    private static final String TAG = YandexDiskShareInfoHelperStarter.class.getSimpleName();
    private final Context mContext;
    private final LifecycleOwner mLifecycleOwner;
    private final WorkManager mWorkManager;

    public YandexDiskShareInfoHelperStarter(Context context, LifecycleOwner lifecycleOwner) {
        mContext = context;
        mLifecycleOwner = lifecycleOwner;
        mWorkManager = WorkManager.getInstance(context);
    }

    public void startGettingShareInfo() {

        OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest.Builder(YandexShareInfoWorker.class)
                .setConstraints(WorkerConstraintsHelper.networkExists())
                .build();

        mWorkManager.beginUniqueWork(TAG, ExistingWorkPolicy.KEEP, oneTimeWorkRequest).enqueue();

        mWorkManager.getWorkInfoByIdLiveData(oneTimeWorkRequest.getId())
                .observe(mLifecycleOwner, new Observer<WorkInfo>() {
                    @Override
                    public void onChanged(WorkInfo workInfo) {
                        switch (workInfo.getState()) {
                            case SUCCEEDED:
                                logShareName(workInfo.getOutputData());
                                break;
                            case FAILED:
                                showWorkIsError(workInfo.getOutputData());
                                break;
                            case CANCELLED:
                                showWorkIsCancelled();
                                break;
                            default:
                                break;
                        }
                    }
                });
    }

    private void logShareName(Data outputData) {
        final String shareName = outputData.getString(YandexShareInfoWorker.SHARE_NAME);
        Log.d(TAG, "share name: "+shareName);
    }

    private void showWorkIsError(Data outputData) {
        final String errorMsg = outputData.getString(YandexShareInfoWorker.ERROR_MSG);
        showToast(mContext.getString(R.string.ERROR_getting_share_info_error, errorMsg));
    }

    private void showWorkIsCancelled() {
        showToast(mContext.getString(R.string.ERROR_getting_share_info_cancelled));
    }

    private void showToast(String text) {
        Toast.makeText(mContext, text, Toast.LENGTH_LONG).show();
    }
}
