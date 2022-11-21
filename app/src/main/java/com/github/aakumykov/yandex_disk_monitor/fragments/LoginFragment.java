package com.github.aakumykov.yandex_disk_monitor.fragments;

import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;

public class LoginFragment extends BasicFragment implements HasCustomTitle {

    public static Fragment create() {
        return new LoginFragment();
    }

    @Override
    public String getTitle() {
        return getString(R.string.LOGIN_FRAGMENT_page_title);
    }
}
