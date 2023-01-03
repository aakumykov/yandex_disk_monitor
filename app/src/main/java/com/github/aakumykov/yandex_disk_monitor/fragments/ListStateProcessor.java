package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.view.View;

import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

public class ListStateProcessor {

    private final FragmentList2Binding mBinding;

    public ListStateProcessor(FragmentList2Binding binding) {
        mBinding = binding;
    }


    public void onListStateChanged(ListState listState) {
        switch (listState.mode) {
            case IDLE:
                showIdleState();
                break;
            case PROGRESS:
                showProgressState((BusyListState) listState);
                break;
            case ERROR:
                showErrorState((ErrorListState) listState);
                break;
            default:
                EnumUtils.throwUnknownValue(listState.mode);
        }
    }


    private void showIdleState() {
        hideError();
        hideProgressBar();
    }

    private void showProgressState(BusyListState listState) {
        showProgressBar();
    }

    private void showErrorState(ErrorListState errorListState) {
        showError(errorListState.getMessage());
    }


    private void showError(String errorMessage) {
        mBinding.errorView.setText(errorMessage);
        mBinding.errorView.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        mBinding.errorView.setText("");
        mBinding.errorView.setVisibility(View.GONE);
    }


    private void showProgressBar() {
        mBinding.progressBar.setVisibility(View.VISIBLE);
    }

    private void hideProgressBar() {
        mBinding.progressBar.setVisibility(View.GONE);
    }

}
