package com.github.aakumykov.yandex_disk_monitor.cloud_items.other;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

public class CustomMenuAction {

    @DrawableRes
    public final int iconRes;

    @StringRes
    public final int titleRes;

    public final Runnable actionRunnable;

    public CustomMenuAction(int iconRes, int titleRes, @NonNull Runnable actionRunnable) {
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.actionRunnable = checkNotNull(actionRunnable);
    }
}
