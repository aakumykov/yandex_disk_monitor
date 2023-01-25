package com.github.aakumykov.yandex_disk_monitor.activities.main_activity2.view_controllers;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.github.aakumykov.yandex_disk_monitor.ItemInputEvent;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class InteractionsDisplayController implements DefaultLifecycleObserver {

    private final FragmentList2Binding mBinding;
    private final EventBus mEventBus;

    public InteractionsDisplayController(Lifecycle lifecycle,
                                         FragmentList2Binding binding,
                                         EventBus eventBus) {
        mBinding = binding;
        mEventBus = eventBus;

        lifecycle.addObserver(this);
    }


    /*public void onItemTouchEvent(ItemTouchEvent itemTouchEvent) {
        switch (itemTouchEvent.mode) {
            case TOUCH_DOWN:
                showDown();
                break;
            case TOUCH_MOVE:
                showMove();
                break;
            case TOUCH_UP:
                showUp();
                break;
            default:
                EnumUtils.throwUnknownValue(itemTouchEvent.mode);
        }
    }*/


    @Override
    public void onStart(@NonNull LifecycleOwner owner) {
        mEventBus.register(this);
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {
        mEventBus.unregister(this);
    }



    @Subscribe
    public void showDown(ItemInputEvent.TouchDown event) {
        resetIndicators();
        showView(mBinding.downView);
    }

    @Subscribe
    public void showUp(ItemInputEvent.TouchUp event) {
        showView(mBinding.upView);
    }

    public void showMove() {
        showView(mBinding.moveView);
    }

    @Subscribe
    public void showClick(ItemInputEvent.Click event) {
        showView(mBinding.clickView);
    }

    @Subscribe
    public void showLongClick(ItemInputEvent.LongClick event) {
        showView(mBinding.longClickView);
    }

    public void resetIndicators() {
        hideView(mBinding.downView);
        hideView(mBinding.upView);
        hideView(mBinding.moveView);
        hideView(mBinding.clickView);
        hideView(mBinding.longClickView);
    }



    private void showView(View view) {
        view.setVisibility(View.VISIBLE);
    }

    private void hideView(View view) {
        view.setVisibility(View.INVISIBLE);
    }


    public void registerToEventBus() {
        mEventBus.register(this);
    }

    public void registerFromEventBus() {
        mEventBus.unregister(this);
    }
}
