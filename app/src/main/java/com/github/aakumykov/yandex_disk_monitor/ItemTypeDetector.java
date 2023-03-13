package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class ItemTypeDetector {

    @NonNull
    public static ItemType guessItemType(@NonNull final String fileName) {

        @Nullable
        String originalFileExtension = FileExtensionExtractor.getFileExtension(fileName);

        if (null == originalFileExtension)
            return ItemType.UNKNOWN;

        final String workedFileExtension = originalFileExtension.toLowerCase();

        switch (workedFileExtension) {
            case "jpg":
            case "jpeg":
            case "png":
            case "bmp":
            case "webp":
                return ItemType.IMAGE;

            case "mp4":
            case "avi":
            case "mkv":
            case "mpeg":
            case "mpg":
                return ItemType.VIDEO;

            default:
                return ItemType.UNKNOWN;
        }
    }


}
