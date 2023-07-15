package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.core.content.res.ResourcesCompat;

public class DrawableHelper {

    public static Drawable colorizeIcon(Context context, @DrawableRes int iconRes, @ColorInt int color) {
        Drawable icon = ResourcesCompat.getDrawable(context.getResources(), iconRes, context.getTheme());
        if (null != icon)
            icon.setTint(color);
        return icon;
    }
}
