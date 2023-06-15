package com.github.aakumykov.yandex_disk_monitor.yandex_disk_client;

import com.github.aakumykov.yandex_disk_client.YandexDiskCloudClient;
import com.github.aakumykov.yandex_disk_monitor.CloudItemCreationHelper;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.yandex.disk.rest.json.Resource;

import javax.inject.Inject;

public class YandexDiskClient extends YandexDiskCloudClient<CloudItem, SortingMode> {

    @Inject
    public YandexDiskClient() {}

    @Override
    public SortingMode convertSortingMode(com.github.aakumykov.yandex_disk_monitor.enums.SortingMode externalSortingMode) {

        switch (externalSortingMode) {

            case BY_FILE_NAME_DIRECT:
                return SortingMode.NAME_DIRECT;

            case BY_FILE_NAME_REVERSE:
                return SortingMode.NAME_REVERSE;

            case BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD:
                return SortingMode.C_TIME_FROM_NEW_TO_OLD;

            case BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW:
                return SortingMode.C_TIME_FROM_OLD_TO_NEW;

            default:
                throw EnumUtils.unknownValueException(externalSortingMode);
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
