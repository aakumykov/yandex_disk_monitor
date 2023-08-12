package com.github.aakumykov.yandex_disk_monitor.utils;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class CloudItemInfoHelper {

    public static String getBasicInfo(CloudItem cloudItem) {

        return "id: " +
                cloudItem.id +
                "\n" +
                "name: " +
                cloudItem.name +
                "\n";
    }

        /*sb.append("cTime: ");
        sb.append(cloudItem.cTime);
        sb.append("\n");

        sb.append("mTime: ");
        sb.append(cloudItem.mTime);
        sb.append("\n");*/
}
