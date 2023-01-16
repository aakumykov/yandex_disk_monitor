package com.github.aakumykov.yandex_disk_monitor;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class InputEventManager {

    private final EventBus mEventBus;

    public InputEventManager(EventBus eventBus) {
        mEventBus = eventBus;
        mEventBus.register(this);
    }


    @Subscribe
    public void onItemClickEvent(ItemInputEvent.Click clickEvent) {

    }


    @Subscribe
    public void onItemLongClickEvent(ItemInputEvent.LongClick longClickEvent) {
        sendEvent(new RecordingEvent.StartRequested(longClickEvent.cloudItem));
    }


    @Subscribe
    void onItemTouchDownEvent(ItemInputEvent.TouchDown touchDownEvent) {

    }


    @Subscribe
    void onItemTouchUpEvent(ItemInputEvent.TouchUp touchUpEvent) {

    }



    private <T> void sendEvent(T eventObject) {
        mEventBus.post(eventObject);
    }

    private <T> void sendStickyEvent(T eventObject) {
        mEventBus.postSticky(eventObject);
    }
}
