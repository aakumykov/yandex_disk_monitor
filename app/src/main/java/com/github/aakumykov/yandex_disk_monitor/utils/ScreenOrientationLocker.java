package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.pm.ActivityInfo;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

public class ScreenOrientationLocker {

    private static final String TAG = ScreenOrientationLocker.class.getSimpleName();
    private final AppCompatActivity mActivity;
    private int mOriginalScreenOrientation;

    public ScreenOrientationLocker(AppCompatActivity activity) {
        mActivity = activity;
    }

    public void lockOrientation() {
        Log.d(TAG, "lockOrientation()");
        mOriginalScreenOrientation = mActivity.getRequestedOrientation();
        mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
    }

    public void restoreOrientation() {
        Log.d(TAG, "restoreOrientation()");
        mActivity.setRequestedOrientation(mOriginalScreenOrientation);
    }
}
