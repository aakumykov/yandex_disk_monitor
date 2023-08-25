package com.github.aakumykov.yandex_disk_monitor.utils.info_helpers;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class PreviewInfoHelper {

    public static String makePreviewInfo(CloudItem cloudItem) {

        if (null == cloudItem)
            return "null";

        return CloudItemInfoHelper.getBasicInfo(cloudItem) +
                "\n" +
                "Preview state: " +
                cloudItem.getPreviewState() +
                "\n" +
                "Error count: " +
                cloudItem.getPreviewErrorCount() +
                "\n" +
                "\n" +
                "Preview error: " +
                cloudItem.getPreviewError() +
                "\n" +
                "\n" +
                "Preview file path: " +
                cloudItem.getPreviewFilePath();
    }
}
