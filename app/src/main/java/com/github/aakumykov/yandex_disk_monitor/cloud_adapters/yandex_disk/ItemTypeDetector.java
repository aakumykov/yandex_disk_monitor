package com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.item_types.ItemType;
import com.github.aakumykov.yandex_disk_monitor.utils.FileExtensionExtractor;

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
