package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;

import com.github.aakumykov.yandex_disk_monitor.R;

public class DialogHelper {

    public static void showText(Context context,  String title, String text) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(text)
                .setPositiveButton(R.string.DIALOG_BUTTON_close, (dialog, which) -> dialog.cancel())
                .create()
                .show();
    }
}
