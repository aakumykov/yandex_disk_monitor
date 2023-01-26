package com.github.aakumykov.yandex_disk_monitor.activities.main_activity2.view_controllers;

import android.view.View;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.ItemInputEvent;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class InteractionsDisplayController {

    @Nullable private FragmentList2Binding mBinding;
    @Nullable private EventBus mEventBus;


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



    private void resetIndicators() {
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


    public void attach(FragmentList2Binding binding, EventBus eventBus) {
        mBinding = binding;
        mEventBus = eventBus;

        mEventBus.register(this);
    }

    public void detach() {
        if (null != mEventBus)
            mEventBus.unregister(this);

        mBinding = null;
        mEventBus = null;
    }
}
