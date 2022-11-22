package com.github.aakumykov.yandex_disk_monitor.app_preferences;

import androidx.annotation.Nullable;

public interface AppPreferences {

    boolean getUpdatesCheckEnabled();

    long getUpdatesCheckInterval();

    long getNewItemsMaxAge();

    @Nullable String getResourceKey();

    boolean getPreparationIsDone();
    void setPreparationIsDone(boolean value);

    boolean getIsDirectSortOrder();

    String getYandexAuthToken();
    void setYandexAuthToken(String authToken);
    void clearYandexAuthToken();
    boolean hasYandexAuthToken();
}
