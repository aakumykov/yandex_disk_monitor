package com.github.aakumykov.yandex_disk_monitor.basics;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.config.NewItemsConstants;
import com.github.aakumykov.yandex_disk_monitor.view_models.ViewModelsFactory;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

public abstract class BasicFragment extends Fragment {

    @Nullable
    private Snackbar mSnackbar;


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        hideSnackbar();
    }


    protected ViewModelsFactory daggerViewModelsFactory() {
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



    protected void showErrorSnackbar(@NonNull View anchorView,
                                     @NonNull String errorMsg,
                                     @NonNull String actionLabel,
                                     @Nullable Runnable action) {
        showSnackbar(anchorView,
                errorMsg,
                actionLabel,
                action,
                R.color.error_snackbar_text);
    }

    private void showSnackbar(@NonNull View anchorView,
                              @NonNull String message,
                              @NonNull String actionLabel,
                              @Nullable Runnable action,
                              @ColorRes int textColor
    ) {
        hideSnackbar();

        mSnackbar = Snackbar.make(anchorView, message, BaseTransientBottomBar.LENGTH_LONG)
                .setTextColor(getResources().getColor(textColor));

        if (null != action)
                mSnackbar.setAction(actionLabel, v -> action.run());

        mSnackbar.show();
    }


    protected void hideSnackbar() {
        if (null != mSnackbar)
            mSnackbar.dismiss();
    }


    protected String newItemsIdFromArguments() {
        final Bundle arguments = getArguments();
        if (null == arguments)
            return null;
        return arguments.getString(NewItemsConstants.KEY_NEW_ITEMS_ID);
    }

}
