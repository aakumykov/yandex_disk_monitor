package com.github.aakumykov.yandex_disk_monitor.view_controllers;

import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

public class RecorderViewController {

    private final View mRecorderView;

    public RecorderViewController(View recorderView) {
        mRecorderView = recorderView;
    }

    public void showRecorderView() {
        mRecorderView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    public void hideRecorderView() {
        mRecorderView.animate()
                .scaleX(0f)
                .scaleY(0f)
                .setDuration(300L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }
}
