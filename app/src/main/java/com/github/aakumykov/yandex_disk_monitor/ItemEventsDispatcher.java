package com.github.aakumykov.yandex_disk_monitor;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class ItemEventsDispatcher {

//    private final EventBus mEventBus;
    private final EventBus mEventBus = EventBus.getDefault();

    public ItemEventsDispatcher(EventBus eventBus) {
//        mEventBus = eventBus;
        mEventBus.register(this);
    }


    @Subscribe
    public void onItemClickEvent(ItemInputEvent.Click event) {

    }


    @Subscribe
    public void onItemLongClickEvent(ItemInputEvent.LongClick event) {
        sendEvent(new RecordingEvent.StartRequested(event.cloudItem));
    }


    @Subscribe
    public void onItemTouchDownEvent(ItemInputEvent.TouchDown event) {

    }


    @Subscribe
    public void onItemTouchUpEvent(ItemInputEvent.TouchUp event) {
        sendEvent(new RecordingEvent.StopRequested(event.cloudItem));
    }



    private <T> void sendEvent(T eventObject) {
        mEventBus.post(eventObject);
    }

    private <T> void sendStickyEvent(T eventObject) {
        mEventBus.postSticky(eventObject);
    }
}
