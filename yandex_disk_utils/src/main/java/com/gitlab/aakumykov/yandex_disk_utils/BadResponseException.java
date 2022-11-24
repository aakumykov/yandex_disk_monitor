package com.gitlab.aakumykov.yandex_disk_utils;

public class BadResponseException extends Exception {
    public BadResponseException(String message) {
        super(message);
    }
}
