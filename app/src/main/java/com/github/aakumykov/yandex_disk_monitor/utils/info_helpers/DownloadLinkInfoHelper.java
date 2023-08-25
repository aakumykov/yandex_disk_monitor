package com.github.aakumykov.yandex_disk_monitor.utils.info_helpers;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class DownloadLinkInfoHelper {

    public static String makeDLInfo(CloudItem cloudItem) {

        if (null == cloudItem)
            return "null";

        return CloudItemInfoHelper.getBasicInfo(cloudItem) +
                "\n" +
                "\n" +
                "Download link state: " +
                cloudItem.getDownloadLinkState() +
                "\n" +
                "\n" +
                "Error count: " +
                cloudItem.getDownloadLinkErrorCount() +
                "\n" +
                "\n" +
                "Download link error: " +
                cloudItem.getDownloadLinkError() +
                "\n" +
                "\n" +
                "Download link: " +
                cloudItem.getDownloadLink();
    }
}
