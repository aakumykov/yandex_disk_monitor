package com.github.aakumykov.yandex_disk_monitor.view_models;

import dagger.assisted.AssistedFactory;

@AssistedFactory
public interface NewItemsCloudFetcherFactory {
    NewItemsCloudFetcher create(String updateCheckId);
}
