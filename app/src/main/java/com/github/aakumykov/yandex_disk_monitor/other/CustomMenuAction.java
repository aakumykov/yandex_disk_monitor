package com.github.aakumykov.yandex_disk_monitor.other;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

public class CustomMenuAction {

    public final int itemId;
    @DrawableRes public final int iconRes;
    @StringRes public final int titleRes;
    public final boolean alwaysVisible;
    @NonNull public final Runnable clickRunnable;
    @Nullable public final Runnable longClickRunnable;
    @Nullable public final CustomMenuAction[] childActions;
    public final boolean keepOrigColors;

    public CustomMenuAction(int itemId, int iconRes, int titleRes, boolean alwaysVisible,
                            @NonNull Runnable clickRunnable) {
            this(itemId,
                iconRes,
                titleRes,
                alwaysVisible,
                false,
                clickRunnable,
                null,
                null);
    }

    public CustomMenuAction(int itemId, int iconRes, int titleRes, boolean alwaysVisible,
                            boolean keepOrigColors,
                            @NonNull Runnable clickRunnable) {
        this(itemId,
                iconRes,
                titleRes,
                alwaysVisible,
                keepOrigColors,
                clickRunnable,
                null,
                null);
    }

    /*public CustomMenuAction(int itemId, int iconRes, int titleRes, boolean alwaysVisible,
                            @NonNull Runnable clickRunnable,
                            @Nullable Runnable longClickRunnable) {
            this(itemId,
                iconRes,
                titleRes,
                alwaysVisible,
                clickRunnable,
                longClickRunnable,
                null);
    }*/

    @Deprecated
    public CustomMenuAction(int itemId, int iconRes, int titleRes, boolean alwaysVisible,
                            @NonNull Runnable clickRunnable,
                            @Nullable CustomMenuAction[] childActions) {
            this(itemId,
                iconRes,
                titleRes,
                alwaysVisible,
                false,
                clickRunnable,
                null,
                childActions);
    }

    public CustomMenuAction(int itemId,
                            int iconRes,
                            int titleRes,
                            boolean alwaysVisible,
                            boolean keepOrigColors,
                            @NonNull Runnable clickRunnable,
                            @Nullable Runnable longClickRunnable,
                            @Nullable CustomMenuAction[] childActions) {
        this.itemId = itemId;
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.alwaysVisible = alwaysVisible;
        this.keepOrigColors = keepOrigColors;
        this.clickRunnable = checkNotNull(clickRunnable);
        this.longClickRunnable = longClickRunnable;
        this.childActions = childActions;
    }
}
