package com.github.aakumykov.yandex_disk_monitor.events;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemAction {

    public final CloudItem cloudItem;

    protected ItemAction(CloudItem cloudItem) {
        this.cloudItem = cloudItem;
    }

    public static class See extends ItemAction {
        public See(CloudItem cloudItem) { super(cloudItem); }
    }

    public static class StartRecordingComment extends ItemAction {
        protected StartRecordingComment(CloudItem cloudItem) {
            super(cloudItem);
        }
    }

    public static class StopRecordingComment extends ItemAction {
        protected StopRecordingComment(CloudItem cloudItem) {
            super(cloudItem);
        }
    }


    public static class PanoramaView extends ItemAction {
        public PanoramaView(CloudItem cloudItem) {
            super(cloudItem);
        }
    }
}
