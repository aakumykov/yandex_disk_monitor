package com.github.aakumykov.yandex_disk_monitor.utils;

import android.graphics.drawable.Drawable;
import android.view.MenuItem;

import androidx.annotation.ColorInt;

public class IconUtils {

    public static void colorizeMenuIcon(MenuItem menuItem, @ColorInt int colorInt) {
        Drawable icon = menuItem.getIcon();
        icon.setTint(colorInt);
        menuItem.setIcon(icon);
    }
}
