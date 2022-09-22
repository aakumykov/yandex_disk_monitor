package com.github.aakumykov.yandex_disk_monitor.update_check_settings;

public abstract class UpdateCheckSettings {

    public abstract boolean isEnabled();
    public abstract long getInterval();
}
