package com.github.aakumykov.yandex_disk_monitor.basics;

import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

public abstract class BasicFragment extends Fragment {

    protected void toast(@StringRes int messageStringRes) {
        toast(getString(messageStringRes));
    }

    protected void toast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
