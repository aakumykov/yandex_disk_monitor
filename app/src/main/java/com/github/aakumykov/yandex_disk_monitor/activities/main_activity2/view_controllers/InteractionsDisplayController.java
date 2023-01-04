package com.github.aakumykov.yandex_disk_monitor.activities.main_activity2.view_controllers;

import android.view.View;

import com.github.aakumykov.yandex_disk_monitor.ItemTouchEvent;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

public class InteractionsDisplayController {

    private final FragmentList2Binding mBinding;

    public InteractionsDisplayController(FragmentList2Binding binding) {
        mBinding = binding;
    }


    public void onItemTouchEvent(ItemTouchEvent itemTouchEvent) {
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
    }


    private void showDown() {
        resetIndicators();
        showView(mBinding.downView);
    }

    private void showUp() {
        showView(mBinding.upView);
    }

    private void showMove() {
        showView(mBinding.moveView);
    }

    private void showClicked() {
        showView(mBinding.clickView);
    }

    private void showLongClicked() {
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

}
