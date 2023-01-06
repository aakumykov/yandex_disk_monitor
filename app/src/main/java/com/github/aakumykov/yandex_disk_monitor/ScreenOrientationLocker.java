package com.github.aakumykov.yandex_disk_monitor;

import android.content.pm.ActivityInfo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.interfaces.ScreenOrientationLockRequester;

import java.util.concurrent.ConcurrentHashMap;

public class ScreenOrientationLocker {

    private final AppCompatActivity mActivity;
    private int mOriginalScreenOrientation;
    private final ConcurrentHashMap<ScreenOrientationLockRequester, LiveData<Boolean>> mLockRequesterMap = new ConcurrentHashMap<>();

    public ScreenOrientationLocker(AppCompatActivity activity) {
        mActivity = activity;
    }


    public void registerOrientationRequester(ScreenOrientationLockRequester lockRequester) {
        final LiveData<Boolean> lockRequestLiveData = lockRequester.getScreenOrientationLockedRequest();
        lockRequestLiveData.observe(mActivity, this::onLockRequestChanged);
        mLockRequesterMap.put(lockRequester, lockRequestLiveData);
    }

    public void unregisterOrientationRequester(ScreenOrientationLockRequester lockRequester) {
        if (mLockRequesterMap.containsKey(lockRequester)) {
            final LiveData<Boolean> liveData = mLockRequesterMap.get(lockRequester);
            if (null != liveData)
                liveData.removeObserver(this::onLockRequestChanged);
            mLockRequesterMap.remove(lockRequester);
        }
    }


    private void onLockRequestChanged(Boolean shouldBeLocked) {
        if (shouldBeLocked)
            lockScreenOrientation();
        else
            unlockScreenOrientation();
    }

    private void lockScreenOrientation() {
        mOriginalScreenOrientation = mActivity.getRequestedOrientation();
        mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
    }

    private void unlockScreenOrientation() {
        mActivity.setRequestedOrientation(mOriginalScreenOrientation);
    }

}
