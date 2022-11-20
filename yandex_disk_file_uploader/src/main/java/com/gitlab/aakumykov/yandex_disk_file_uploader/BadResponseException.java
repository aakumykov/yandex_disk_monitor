package com.gitlab.aakumykov.yandex_disk_file_uploader;

public class BadResponseException extends Exception {
    public BadResponseException(String message) {
        super(message);
    }
}
