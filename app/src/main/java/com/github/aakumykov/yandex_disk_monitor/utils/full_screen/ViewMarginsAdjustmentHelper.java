package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import android.view.ViewGroup;

import androidx.core.graphics.Insets;

public class ViewMarginsAdjustmentHelper {

    public static void adjustTopMarginToInsets(ViewGroup viewGroup, Insets insets) {
        adjustTopMarginTo(viewGroup, insets.top);
    }

    public static void adjustTopMarginTo(ViewGroup viewGroup, int insetValue) {
        ViewGroup.MarginLayoutParams mlp = marginLayoutParams(viewGroup);
        mlp.topMargin = insetValue;
        viewGroup.setLayoutParams(mlp);
    }

    private static ViewGroup.MarginLayoutParams marginLayoutParams(ViewGroup viewGroup) {
        final ViewGroup.LayoutParams lp = viewGroup.getLayoutParams();
        return  (ViewGroup.MarginLayoutParams) lp;
    }
}
