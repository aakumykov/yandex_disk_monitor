package com.github.aakumykov.yandex_disk_monitor.utils;

import android.view.Menu;

public class MenuUtils {

    public static void setAllItemsEnabled(Menu menu, boolean isActive) {
        for (int i=0; i<menu.size(); i++)
            menu.getItem(i).setEnabled(isActive);
    }
}
