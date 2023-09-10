package com.github.aakumykov.yandex_disk_monitor.app_preferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

public interface AppPreferences {

    boolean getUpdatesCheckEnabled();

    long getUpdatesCheckInterval();

    long getNewItemsMaxAge();

    @Nullable String getResourceKey();
    void setResourceKey(@NonNull String resourceKey);

    boolean getPreparationIsDone();
    void setPreparationIsDone(boolean value);

    boolean getIsSortFromNewToOld();

    String getYandexAuthToken();
    void setYandexAuthToken(String authToken);
    void clearYandexAuthToken();
    boolean hasYandexAuthToken();

    LiveData<String> getAuthTokenLiveData();

    String getShareName();
    void setShareName(String name);

//    boolean isAudioPermissionGranted();
//    void setIsAudioPermissionGranted(boolean isGranted);
}
