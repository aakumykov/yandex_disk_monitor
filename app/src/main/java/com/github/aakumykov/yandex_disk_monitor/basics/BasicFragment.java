package com.github.aakumykov.yandex_disk_monitor.basics;

import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

public abstract class BasicFragment extends Fragment {

    protected void showToast(@StringRes int messageStringRes) {
        showToast(getString(messageStringRes));
    }

    protected void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
