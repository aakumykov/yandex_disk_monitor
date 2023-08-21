package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import android.view.ViewGroup;

import androidx.core.graphics.Insets;

public class ViewMarginsAdjustmentHelper {

    public static void adjustTopMarginToInsets(ViewGroup viewGroup, Insets insets) {
        ViewGroup.MarginLayoutParams mlp = marginLayoutParams(viewGroup);
        mlp.topMargin = insets.top;
        viewGroup.setLayoutParams(mlp);
    }

    private static ViewGroup.MarginLayoutParams marginLayoutParams(ViewGroup viewGroup) {
        final ViewGroup.LayoutParams lp = viewGroup.getLayoutParams();
        return  (ViewGroup.MarginLayoutParams) lp;
    }
}
