package com.github.aakumykov.yandex_disk_monitor;

import java.util.List;

public interface Repository {

    List<DiskItem> getList();
}
