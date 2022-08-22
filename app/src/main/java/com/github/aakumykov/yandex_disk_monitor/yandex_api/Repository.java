package com.github.aakumykov.yandex_disk_monitor.yandex_api;

import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListItem;

import java.util.List;

public interface Repository {

    List<ListItem> getList();
}
