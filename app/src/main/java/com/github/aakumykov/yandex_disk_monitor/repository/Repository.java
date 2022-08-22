package com.github.aakumykov.yandex_disk_monitor.repository;

import com.github.aakumykov.yandex_disk_monitor.model.DiskItem;

import java.util.List;

public interface Repository {

    List<DiskItem> getList();
}
