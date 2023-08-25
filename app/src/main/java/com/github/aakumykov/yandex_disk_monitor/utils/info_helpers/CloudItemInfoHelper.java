package com.github.aakumykov.yandex_disk_monitor.utils.info_helpers;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class CloudItemInfoHelper {

    public static String getBasicInfo(CloudItem cloudItem) {

        return "id: " +
                cloudItem.id +
                "\n" +
                "\n" +
                "name: " +
                cloudItem.name;
    }

        /*sb.append("cTime: ");
        sb.append(cloudItem.cTime);
        sb.append("\n");

        sb.append("mTime: ");
        sb.append(cloudItem.mTime);
        sb.append("\n");*/
}
