package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class ItemEventsDispatcher {

    private final AppPreferences mAppPreferences;
    private final EventBus mEventBus;

    public ItemEventsDispatcher(AppPreferences appPreferences, EventBus eventBus) {
        mAppPreferences = appPreferences;
        mEventBus = eventBus;
    }


    public void activate() {
        mEventBus.register(this);
    }

    public void deactivate() {
        mEventBus.unregister(this);
    }


    @Subscribe
    public void onItemClickEvent(ItemInputEvent.Click event) {
        sendEvent(new ItemAction.See(event.cloudItem));
    }

    @Subscribe
    public void onItemLongClickEvent(ItemInputEvent.LongClick event) {
        if (mAppPreferences.hasYandexAuthToken())
            sendEvent(new ItemAction.StartRecordingComment(event.cloudItem));
    }

    @Subscribe
    public void onItemTouchDownEvent(ItemInputEvent.TouchDown event) {

    }

    @Subscribe
    public void onItemTouchUpEvent(ItemInputEvent.TouchUp event) {
        sendEvent(new ItemAction.StopRecordingComment(event.cloudItem));
    }



    private <T> void sendEvent(T eventObject) {
        mEventBus.post(eventObject);
    }

    private <T> void sendStickyEvent(T eventObject) {
        mEventBus.postSticky(eventObject);
    }
}
