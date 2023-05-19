package com.github.aakumykov.yandex_disk_monitor.events;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemInputEvent {

    public final Mode mode;
    public final CloudItem cloudItem;


    public ItemInputEvent(Mode mode, CloudItem cloudItem) {
        this.cloudItem = cloudItem;
        this.mode = mode;
    }


    public final static class Click extends ItemInputEvent {
        public Click(CloudItem cloudItem) {
            super(Mode.CLICK, cloudItem);
        }
    }

    public final static class LongClick extends ItemInputEvent {
        public LongClick(CloudItem cloudItem) {
            super(Mode.LONG_CLICK, cloudItem);
        }
    }

    public final static class TouchDown extends ItemInputEvent {
        public TouchDown(CloudItem cloudItem) {
            super(Mode.TOUCH_DOWN, cloudItem);
        }
    }

    public final static class TouchUp extends ItemInputEvent {
        public TouchUp(CloudItem cloudItem) {
            super(Mode.TOUCH_UP, cloudItem);
        }
    }

    public final static class PanoramaViewRequest extends ItemInputEvent {
        public PanoramaViewRequest(CloudItem cloudItem) {
            super(Mode.PANORAMA_VIEW, cloudItem);
        }
    }


    public enum Mode {
        TOUCH_DOWN,
        TOUCH_UP,
        CLICK,
        LONG_CLICK,
        PANORAMA_VIEW
    }

}
