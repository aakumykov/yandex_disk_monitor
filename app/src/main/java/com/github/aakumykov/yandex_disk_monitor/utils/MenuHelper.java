package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;

import androidx.core.content.res.ResourcesCompat;

import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;

public class MenuHelper {

    public static void addMenuItem(Context context,  Menu menu, CustomMenuAction menuAction) {

        Drawable icon = ResourcesCompat.getDrawable(context.getResources(), menuAction.iconRes, context.getTheme());
        if (null != icon)
            icon.setTint(Color.WHITE);

        MenuItem menuItem = menu.add(menuAction.titleRes);

        menuItem.setIcon(icon);
        menuItem.setOnMenuItemClickListener(item -> {
            menuAction.actionRunnable.run();
            return true;
        });

        menuItem.setShowAsAction(menuAction.alwaysVisible ?
                MenuItem.SHOW_AS_ACTION_ALWAYS :
                MenuItem.SHOW_AS_ACTION_NEVER
        );
    }
}
