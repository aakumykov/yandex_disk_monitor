package com.github.aakumykov.yandex_disk_monitor.events;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemTouchEvent {

    public final CloudItem cloudItem;
    public final Mode mode;

    public ItemTouchEvent(Mode mode, CloudItem cloudItem) {
        this.mode = mode;
        this.cloudItem = cloudItem;
    }

    public static Move MOVE(CloudItem cloudItem) {
        return new Move(cloudItem);
    }

    public static Up UP(CloudItem cloudItem) {
        return new Up(cloudItem);
    }

    public static Down DOWN(CloudItem cloudItem) {
        return new Down(cloudItem);
    }

    public enum Mode {
        TOUCH_DOWN,
        TOUCH_UP,
        TOUCH_MOVE
    }

    public static class Down extends ItemTouchEvent {
        public Down(CloudItem cloudItem) {
            super(Mode.TOUCH_DOWN, cloudItem);
        }
    }

    public static class Up extends ItemTouchEvent {
        public Up(CloudItem cloudItem) {
            super(Mode.TOUCH_UP, cloudItem);
        }
    }

    public static class Move extends ItemTouchEvent {
        public Move(CloudItem cloudItem) {
            super(Mode.TOUCH_MOVE, cloudItem);
        }
    }
}
