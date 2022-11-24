package com.github.aakumykov.yandex_disk_monitor.basics;

import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.view_models.ViewModelsFactory;

public abstract class BasicFragment extends Fragment {

    protected ViewModelsFactory viewModelsFactory() {
        return ((App) requireActivity().getApplication()).getAppComponent().getViewModelsFactory();
    }

    protected void showToast(String text) {
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show();
    }

    protected void showToast(@StringRes int stringRes) {
        showToast(getString(stringRes));
    }

    protected void showLongToast(String text) {
        Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show();
    }
}
