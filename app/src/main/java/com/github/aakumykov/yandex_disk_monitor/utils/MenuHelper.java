package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.core.content.res.ResourcesCompat;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;

public class MenuHelper {

    /**
     *  @param context
     * @param menu
     * @param customActions
     */
    public static void generateMenu(Context context, Menu menu,
                                    CustomMenuAction[] customActions, boolean isSubmenu) {

        for (CustomMenuAction anAction : customActions) {

            if (null != anAction.childActions){
                Menu subMenu = addItemToMenu(context, menu, anAction, false);
                generateMenu(context, subMenu, anAction.childActions, true);
            }
            else
                addItemToMenu(context, menu, anAction, isSubmenu);
        }
    }


    private static Menu addItemToMenu(Context context, final Menu menu,
                                      CustomMenuAction menuAction, boolean itemInSubmenu) {

        Menu returnedMenu;
        MenuItem menuItem;

        final boolean isSubmenu = null != menuAction.childActions;

        if (isSubmenu) {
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

        if (itemInSubmenu)
            menuItem.setIcon(makeGreyIcon(context, menuAction.iconRes));
        else
            menuItem.setIcon(makeWhiteIcon(context, menuAction.iconRes));

        menuItem.setShowAsAction(menuAction.alwaysVisible ?
                MenuItem.SHOW_AS_ACTION_ALWAYS :
                MenuItem.SHOW_AS_ACTION_NEVER
        );

        return returnedMenu;
    }

    private static Drawable makeGreyIcon(Context context, @DrawableRes int iconRes) {
        return colorizeIcon(context, iconRes, context.getResources().getColor(R.color.submenu_icon_color));
    }

    private static Drawable makeWhiteIcon(Context context, @DrawableRes int iconRes) {
        return colorizeIcon(context, iconRes, context.getResources().getColor(R.color.menu_icon_color));
    }

    private static Drawable colorizeIcon(Context context, @DrawableRes int iconRes, @ColorInt int color) {
        Drawable icon = ResourcesCompat.getDrawable(context.getResources(), iconRes, context.getTheme());
        if (null != icon)
            icon.setTint(color);
        return icon;
    }
}
