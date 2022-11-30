package com.gitlab.aakumykov.yandex_disk_utils.file_checker;

public class YandexDiskError {

    public final String message;
    public final String error;
    public final String description;

    public YandexDiskError(String message, String error, String description) {
        this.message = message;
        this.error = error;
        this.description = description;
    }

    @Override
    public String toString() {
        return "YandexDiskError{" +
                "message='" + message + '\'' +
                ", error='" + error + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
