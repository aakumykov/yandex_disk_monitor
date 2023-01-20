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
    void onItemTouchDownEvent(ItemInputEvent.TouchDown event) {

    }


    /*@Subscribe
    void onItemTouchUpEvent(ItemInputEvent.TouchUp event) {
        sendEvent(new RecordingEvent.StopRequested(event.cloudItem));
    }*/


    @Subscribe
    public void onItemTouchUp2Event(ItemInputEvent.TouchUp2 touchUp2) {
        mEventBus.postSticky(new RecordingEvent.Stopped(touchUp2.cloudItem));
    }


    private <T> void sendEvent(T eventObject) {
        mEventBus.post(eventObject);
    }

    private <T> void sendStickyEvent(T eventObject) {
        mEventBus.postSticky(eventObject);
    }
}
