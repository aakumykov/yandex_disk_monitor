package com.github.aakumykov.yandex_disk_monitor.basics;

import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

public abstract class BasicFragment extends Fragment {

    protected void showToast(String text) {
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show();
    }

    protected void showToast(@StringRes int stringRes) {
        showToast(getString(stringRes));
    }
}
