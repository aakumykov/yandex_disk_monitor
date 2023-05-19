package com.github.aakumykov.yandex_disk_monitor.events;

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
    public void onGridItemClickEvent(ItemInputEvent.Click event) {
        mEventBus.post(new ItemAction.See(event.cloudItem));
    }

    @Subscribe
    public void onGridItemLongClickEvent(ItemInputEvent.LongClick event) {
        if (mAppPreferences.hasYandexAuthToken())
            mEventBus.post(new ItemAction.StartRecordingComment(event.cloudItem));
    }

    @Subscribe
    public void onGridItemTouchDownEvent(ItemInputEvent.TouchDown event) {

    }

    @Subscribe
    public void onGridItemTouchUpEvent(ItemInputEvent.TouchUp event) {
        mEventBus.post(new ItemAction.StopRecordingComment(event.cloudItem));
    }


    // FIXME: зачем прогонять через этот диспетчер, если событие безусловно?
    @Subscribe
    public void onPanoramaViewRequestEvent(ItemInputEvent.PanoramaViewRequest event) {
        mEventBus.post(new ItemAction.PanoramaView(event.cloudItem));
    }
}
