package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.res.ResourcesCompat;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;

public class MenuHelper {

    /**
     *  @param context
     * @param menu
     * @param customActions
     */
    public static void generateMenu(Context context,
                                    Menu menu,
                                    CustomMenuAction[] customActions,
                                    boolean isSubmenu
    ) {
        for (CustomMenuAction customMenuAction : customActions) {

            if (null != customMenuAction.childActions){
                Menu subMenu = addItemToMenu(context, menu, customMenuAction, false);
                generateMenu(context, subMenu, customMenuAction.childActions, true);
            }
            else
                addItemToMenu(context, menu, customMenuAction, isSubmenu);
        }
    }


    private static Menu addItemToMenu(Context context,
                                      final Menu menu,
                                      CustomMenuAction customMenuAction,
                                      boolean itemInSubmenu
    ) {
        Menu returnedMenu;
        MenuItem menuItem;

        final boolean isSubmenu = null != customMenuAction.childActions;

        if (isSubmenu) {
            final int itemId = customMenuAction.itemId;

            returnedMenu = menu.addSubMenu(0, itemId, 0, customMenuAction.titleRes);
            menuItem = menu.findItem(itemId);
        }
        else {
            returnedMenu = menu;
            menuItem = menu.add(0, customMenuAction.itemId, 0, customMenuAction.titleRes);

            menuItem.setOnMenuItemClickListener(item -> {
                customMenuAction.clickRunnable.run();
                return true;
            });
        }

        if (itemInSubmenu)
            menuItem.setIcon(makeGreyIcon(context, customMenuAction.iconRes));
        else
            menuItem.setIcon(makeWhiteIcon(context, customMenuAction.iconRes));

        menuItem.setShowAsAction(customMenuAction.alwaysVisible ?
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

    public static void updateItem(Menu menu,
                                  @IdRes int itemId,
                                  @DrawableRes int iconRes,
                                  @StringRes int titleRes,
                                  @NonNull Runnable onClickRunnable
    ) {
        if (null == menu)
            return;

        final MenuItem menuItem = menu.findItem(itemId);
        if (null == menuItem)
            return;

        menuItem.setTitle(titleRes);
        menuItem.setIcon(iconRes);
        menuItem.setOnMenuItemClickListener(item -> {
            onClickRunnable.run();
            return true;
        });
    }
}
