package com.github.aakumykov.yandex_disk_monitor.interfaces;

import androidx.annotation.ColorRes;

public interface HasToolbarColor {
    @ColorRes int getBackgroundColor();
    @ColorRes int getTitleColor();
}
