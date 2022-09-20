package com.github.aakumykov.yandex_disk_monitor.decorators;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;

public class DisplayedItem {

    private final CloudItem mCloudItem;

    public DisplayedItem(CloudItem cloudItem) {
        mCloudItem = cloudItem;
    }

    public boolean hasError() {
        return hasPreviewError() ||
                hasDownloadLinkError() ||
                hasImageError();
    }

    private boolean hasPreviewError() {
        return OpState.isError(mCloudItem.getPreviewState());
    }

    private boolean hasDownloadLinkError() {
        return OpState.isError(mCloudItem.getDownloadLinkState());
    }

    private boolean hasImageError() {
        return OpState.isError(mCloudItem.getImageState());
    }
}
