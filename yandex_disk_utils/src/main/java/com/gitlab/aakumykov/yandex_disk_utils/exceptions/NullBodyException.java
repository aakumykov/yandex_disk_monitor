package com.gitlab.aakumykov.yandex_disk_utils.exceptions;

public class NullBodyException extends BadResponseException {

    public NullBodyException() {
        super("Response body is null");
    }
}
