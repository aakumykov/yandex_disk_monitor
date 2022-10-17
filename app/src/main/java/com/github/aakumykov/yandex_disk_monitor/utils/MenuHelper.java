package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.DrawableRes;
import androidx.core.content.res.ResourcesCompat;

import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;

public class MenuHelper {

    public static void addItemsToMenu(Context context, Menu menu, CustomMenuAction[] customActions) {
        for (CustomMenuAction anAction : customActions) {
            if (null != anAction.childActions){
                Menu subMenu = addOneItemToMenu(context, menu, anAction, true);
                addItemsToMenu(context, subMenu, anAction.childActions);
            }
            else
                addOneItemToMenu(context, menu, anAction, false);
        }
    }


    private static Menu addOneItemToMenu(Context context, final Menu menu,
                                         CustomMenuAction menuAction, boolean toSubmenu) {

        Menu returnedMenu;
        MenuItem menuItem;

        if (toSubmenu) {
            int itemId = View.generateViewId();
            returnedMenu = menu.addSubMenu(0, itemId, 0, menuAction.titleRes);
            menuItem = menu.findItem(itemId);
        }
        else {
            returnedMenu = menu;
            menuItem = menu.add(menuAction.titleRes);

            menuItem.setOnMenuItemClickListener(item -> {
                menuAction.actionRunnable.run();
                return true;
            });
        }

        menuItem.setIcon(makeWhiteIcon(context, menuAction.iconRes));

        menuItem.setShowAsAction(menuAction.alwaysVisible ?
                MenuItem.SHOW_AS_ACTION_ALWAYS :
                MenuItem.SHOW_AS_ACTION_NEVER
        );

        return returnedMenu;
    }

    private static Drawable makeWhiteIcon(Context context, @DrawableRes int iconRes) {
        Drawable icon = ResourcesCompat.getDrawable(context.getResources(), iconRes, context.getTheme());
        if (null != icon)
            icon.setTint(Color.WHITE);
        return icon;
    }
}
