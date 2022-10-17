package com.github.aakumykov.yandex_disk_monitor.other;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

public class CustomMenuAction {

    @DrawableRes public final int iconRes;
    @StringRes public final int titleRes;
    public final boolean alwaysVisible;
    public final Runnable actionRunnable;
    @Nullable public final CustomMenuAction[] childActions;

    public CustomMenuAction(int iconRes, int titleRes, boolean alwaysVisible, @NonNull Runnable actionRunnable) {
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.alwaysVisible = alwaysVisible;
        this.actionRunnable = checkNotNull(actionRunnable);
        this.childActions = null;
    }

    public CustomMenuAction(int iconRes, int titleRes, boolean alwaysVisible,
                            @NonNull Runnable actionRunnable, @Nullable CustomMenuAction[] childActions) {
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.alwaysVisible = alwaysVisible;
        this.actionRunnable = checkNotNull(actionRunnable);
        this.childActions = childActions;
    }
}
