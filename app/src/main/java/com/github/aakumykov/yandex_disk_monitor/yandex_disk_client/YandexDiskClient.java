package com.github.aakumykov.yandex_disk_monitor.yandex_disk_client;

import com.github.aakumykov.yandex_disk_client.LibrarySortingMode;
import com.github.aakumykov.yandex_disk_client.YandexDiskCloudClient;
import com.github.aakumykov.yandex_disk_monitor.CloudItemCreationHelper;
import com.github.aakumykov.yandex_disk_monitor.enums.ClientSortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.yandex.disk.rest.json.Resource;

import javax.inject.Inject;

public class YandexDiskClient extends YandexDiskCloudClient<CloudItem, ClientSortingMode> {

    @Inject
    public YandexDiskClient() {}

    @Override
    public LibrarySortingMode convertSortingMode(ClientSortingMode clientSortingMode) {

        switch (clientSortingMode) {

            case BY_FILE_NAME_DIRECT:
                return LibrarySortingMode.NAME_DIRECT;

            case BY_FILE_NAME_REVERSE:
                return LibrarySortingMode.NAME_REVERSE;

            case BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD:
                return LibrarySortingMode.C_TIME_FROM_NEW_TO_OLD;

            case BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW:
                return LibrarySortingMode.C_TIME_FROM_OLD_TO_NEW;

            default:
                throw EnumUtils.unknownValueException(clientSortingMode);
        }
    }

    @Override
    public CloudItem cloudItemToLocalItem(Resource resource) {
        return CloudItemCreationHelper.cloudItemFromYandexDiskResource(resource);
    }

    @Override
    public String cloudFileToString(Resource resource) {
        return "[Yandex.Disk file: "+resource.getName()+"]";
    }
}
