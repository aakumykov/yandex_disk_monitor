package com.github.aakumykov.yandex_disk_monitor.fragments.bb_main_activity_tabs;

import android.util.Log;

import androidx.lifecycle.Observer;
import androidx.work.WorkInfo;

public abstract class WorkerObserver implements Observer<WorkInfo> {

    private static final String TAG = WorkerObserver.class.getSimpleName();

    @Override
    public void onChanged(WorkInfo workInfo) {

        final WorkInfo.State state = workInfo.getState();

        if (state.equals(WorkInfo.State.RUNNING))
            onRunning(workInfo);
        else if (state.equals(WorkInfo.State.SUCCEEDED))
            onSucceeded(workInfo);
        else if (state.equals(WorkInfo.State.FAILED))
            onFailed(workInfo);
        else if (state.equals(WorkInfo.State.ENQUEUED))
            onEnqueued(workInfo);
        else if (state.equals(WorkInfo.State.CANCELLED))
            onCancelled(workInfo);
        else if (state.equals(WorkInfo.State.BLOCKED))
            onBlocked(workInfo);
        else
            Log.e(TAG, "Неизвестное значение WorkInfo.State: "+state);
    }

    public abstract void onSucceeded(WorkInfo workInfo);
    public abstract void onFailed(WorkInfo workInfo);
    public void onRunning(WorkInfo workInfo) {}
    public void onEnqueued(WorkInfo workInfo) {}
    public void onBlocked(WorkInfo workInfo) {}
    public void onCancelled(WorkInfo workInfo) {}
}
