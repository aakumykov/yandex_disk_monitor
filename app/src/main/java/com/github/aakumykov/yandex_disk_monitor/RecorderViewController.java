package com.github.aakumykov.yandex_disk_monitor;

import android.view.animation.AccelerateDecelerateInterpolator;

import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;

public class RecorderViewController {

    private final FragmentList2Binding mBinding;

    public RecorderViewController(FragmentList2Binding binding) {
        mBinding = binding;
    }

    public void showRecorderView() {
        mBinding.recorderView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    public void hideRecorderView() {
        mBinding.recorderView.animate()
                .scaleX(0f)
                .scaleY(0f)
                .setDuration(300L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }
}
