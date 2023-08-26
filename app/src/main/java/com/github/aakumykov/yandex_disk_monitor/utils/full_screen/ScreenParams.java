package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import androidx.core.graphics.Insets;

public class ScreenParams {

    public final boolean activityFitsSystemWindows;
    public final Insets insets;
    public final boolean statusBarVisible;
    public final boolean navigationBarVisible;

    public ScreenParams(boolean isFitsSystemWindows, Insets insets,
                        boolean statusBarVisible, boolean navigationBarVisible
    ) {
        this.activityFitsSystemWindows = isFitsSystemWindows;
        this.insets = insets;
        this.statusBarVisible = statusBarVisible;
        this.navigationBarVisible = navigationBarVisible;
    }
}
