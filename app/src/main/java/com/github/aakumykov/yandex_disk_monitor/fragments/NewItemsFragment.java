package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.TimeHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorker;

import java.util.List;

public class NewItemsFragment extends ListFragment {

    private long mLastLaunchTime = 0L;
    private BroadcastReceiver mNewItemsBroadcastReceiver;
    private final TimeHolder mTimeHolder = TimeHolder.getInstance();

    public static Fragment create() {
        return new NewItemsFragment();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        // TODO: переделать в LaunchTimeSupplier
        mLastLaunchTime = App.getLastLaunchTime(requireContext());

        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        registerNewItemsBroadcastReceiver();
    }

    @Override
    public void onPause() {
        super.onPause();
        unregisterNewItemsBroadcastReceiver();
    }

    @Override
    protected LiveData<List<CloudItem>> getListLiveData() {
        LiveData<List<CloudItem>> liveData = viewModel().getNewItemsLiveData(mTimeHolder.getTime());
        mTimeHolder.storeCurrentTime();
        return liveData;
    }

    private void registerNewItemsBroadcastReceiver() {

        final IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UpdatesCheckWorker.EVENT_NEW_ITEMS);

        mNewItemsBroadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                processNewItemsBroadcastMessage(intent);
            }
        };

        requireContext().registerReceiver(mNewItemsBroadcastReceiver,
                intentFilter);
    }

    private void unregisterNewItemsBroadcastReceiver() {
        if (null != mNewItemsBroadcastReceiver)
            requireContext().unregisterReceiver(mNewItemsBroadcastReceiver);
    }

    @Override
    public String getTitle() {
        return getString(R.string.NEW_ITEMS_FRAGMENT_page_title);
    }


    private void processNewItemsBroadcastMessage(Intent intent) {
        List<String> newItemsNameList = intent.getStringArrayListExtra(UpdatesCheckWorker.KEY_NEW_ITEMS_NAME_LIST);
    }
}
