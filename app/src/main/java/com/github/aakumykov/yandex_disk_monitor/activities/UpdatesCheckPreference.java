package com.github.aakumykov.yandex_disk_monitor.activities;

public class UpdatesCheckPreference {

    private boolean isEnabled;
    private int interval;
    private String newItemsMaxAge;

    public UpdatesCheckPreference() {
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public String getNewItemsMaxAge() {
        return newItemsMaxAge;
    }

    public void setNewItemsMaxAge(String newItemsMaxAge) {
        this.newItemsMaxAge = newItemsMaxAge;
    }
}
