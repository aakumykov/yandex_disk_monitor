package com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository;

public class CloudItemRepositoryDuplicateException extends Exception {

    public CloudItemRepositoryDuplicateException(Exception e) {
        super(e);
    }
}
