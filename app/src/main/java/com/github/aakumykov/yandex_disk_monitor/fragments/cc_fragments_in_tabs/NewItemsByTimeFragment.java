package com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.Date;
import java.util.List;

public class NewItemsByTimeFragment extends ItemsGridFragment {

    private AppPreferences mAppPreferences;

    public static NewItemsByTimeFragment create() {
        return new NewItemsByTimeFragment();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mAppPreferences = App.getAppComponentStatic().getAppPreferences();
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public String getTitle() {
        return getString(R.string.NEW_ITEMS_FRAGMENT_page_title);
    }

    @Override
    protected LiveData<List<CloudItem>> getItemsListLiveData() {
        final long currentTime = new Date().getTime();
        final long period = currentTime - mAppPreferences.getNewItemsMaxAge();
        return mItemsGridViewModel.getListNewerThanTime(period);
    }
}
