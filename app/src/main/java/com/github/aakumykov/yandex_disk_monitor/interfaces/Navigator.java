package com.github.aakumykov.yandex_disk_monitor.interfaces;

public interface Navigator {
    void goBack();
    void goToLogin();
    void goToPreferences();
    void goToNewItems();
    void goToMainScreen(boolean clearBackStack);
    void goToPreparation();

    void exitApp();
}
