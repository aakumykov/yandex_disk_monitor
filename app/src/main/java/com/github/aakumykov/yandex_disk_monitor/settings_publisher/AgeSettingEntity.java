package com.github.aakumykov.yandex_disk_monitor.settings_publisher;

public class AgeSettingEntity extends SettingEntity {

    public final long maxAge;

    public AgeSettingEntity(long maxAge) {
        this.maxAge = maxAge;
    }
}
