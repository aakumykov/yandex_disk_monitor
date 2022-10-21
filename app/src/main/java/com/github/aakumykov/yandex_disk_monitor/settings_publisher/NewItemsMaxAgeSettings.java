package com.github.aakumykov.yandex_disk_monitor.settings_publisher;

public class NewItemsMaxAgeSettings extends SettingsEntity {

    public final long maxAge;

    public NewItemsMaxAgeSettings(long maxAge) {
        this.maxAge = maxAge;
    }
}
