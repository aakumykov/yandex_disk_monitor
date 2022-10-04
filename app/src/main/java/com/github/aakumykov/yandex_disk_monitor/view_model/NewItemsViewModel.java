package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import java.util.UUID;

public class NewItemsViewModel extends AndroidViewModel {

    @Nullable
    private LiveData<WorkInfo> mUpdatesCheckWorkerLiveData;
    private final WorkManager mWorkManager;


    public NewItemsViewModel(@NonNull Application application) {
        super(application);
        mWorkManager = WorkManager.getInstance(application);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromUpdatesCheckWorker();
    }

    public void listenForUpdatesChecker(@NonNull UUID workId) {
        if (null == mUpdatesCheckWorkerLiveData) {
            mUpdatesCheckWorkerLiveData = mWorkManager.getWorkInfoByIdLiveData(workId);
            mUpdatesCheckWorkerLiveData.observeForever(this::onUpdatesCheckerStatusChanged);
        }
    }

    private void unsubscribeFromUpdatesCheckWorker() {
        if (null != mUpdatesCheckWorkerLiveData)
            mUpdatesCheckWorkerLiveData.removeObserver(this::onUpdatesCheckerStatusChanged);
    }

    private void onUpdatesCheckerStatusChanged(WorkInfo workInfo) {

    }

}
