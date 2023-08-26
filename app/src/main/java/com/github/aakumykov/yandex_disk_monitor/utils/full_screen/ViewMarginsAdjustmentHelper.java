package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;

public class ViewMarginsAdjustmentHelper {

    public static void adjustTopMarginToInsets(View view, Insets insets) {
        adjustTopMarginTo(view, insets.top);
    }

    public static void adjustTopMarginTo(View view, int topInsetValue) {
        ViewGroup.MarginLayoutParams mlp = marginLayoutParams(view);
        mlp.topMargin = topInsetValue;
        view.setLayoutParams(mlp);
    }

    public static void adjustBottomMarginToInsets(View view, Insets insets) {
        adjustBottomMarginTo(view, insets.bottom);
    }

    public static void adjustBottomMarginTo(View view, int bottomInsetValue) {
        ViewGroup.MarginLayoutParams mlp = marginLayoutParams(view);
        mlp.bottomMargin = bottomInsetValue;
        view.setLayoutParams(mlp);
    }

    private static ViewGroup.MarginLayoutParams marginLayoutParams(View view) {
        final ViewGroup.LayoutParams lp = view.getLayoutParams();
        return  (ViewGroup.MarginLayoutParams) lp;
    }
}
