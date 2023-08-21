package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import android.view.View;

public class ToolbarShowHideHelper {

    private final View mToolbar;

    public ToolbarShowHideHelper(View toolbar) {
        mToolbar = toolbar;
    }

    public void showToolbarWithAnimation() {
        mToolbar.animate()
                .alpha(1f)
                .translationY(0)
                .withStartAction(() -> mToolbar.setVisibility(View.VISIBLE))
                .start();
    }

    public void hideToolbarWithAnimation() {
        mToolbar.animate()
                .alpha(0f)
                .translationY(-1 * mToolbar.getHeight())
                .withEndAction(() -> mToolbar.setVisibility(View.GONE))
                .start();
    }
}
