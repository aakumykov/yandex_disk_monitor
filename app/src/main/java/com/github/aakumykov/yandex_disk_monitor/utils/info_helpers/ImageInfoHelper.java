package com.github.aakumykov.yandex_disk_monitor.utils.info_helpers;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ImageInfoHelper {

    public static String makeImageInfo(CloudItem cloudItem) {

        if (null == cloudItem)
            return "null";

        return CloudItemInfoHelper.getBasicInfo(cloudItem) +
                "\n" +
                "\n" +
                "Image state: " +
                cloudItem.getImageState() +
                "\n" +
                "\n" +
                "Error count: " +
                cloudItem.getImageErrorCount() +
                "\n" +
                "\n" +
                "Image error: " +
                cloudItem.getImageError() +
                "\n" +
                "\n" +
                "Image file path: " +
                cloudItem.getImageFilePath();
    }
}
