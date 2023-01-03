package com.github.aakumykov.yandex_disk_monitor.fragments;

import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;

public class ListFragment2 extends Fragment implements HasCustomTitle {


    public static ListFragment2 create() {
        return new ListFragment2();
    }

    @Override
    public String getTitle() {
        return getString(R.string.ALL_ITEMS_FRAGMENT_page_title);
    }
}
