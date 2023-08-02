package com.github.aakumykov.yandex_disk_monitor.utils;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;

public class ToolbarCreationHelper {

    public static androidx.appcompat.widget.Toolbar createToolbarForConstraintLayout(@LayoutRes int toolbarLayoutResource,
                                                           ConstraintLayout parent)
    {
        androidx.appcompat.widget.Toolbar toolbar = inflateToolbarFromLayout(toolbarLayoutResource, parent);
        applyConstraints(toolbar, parent);
        return toolbar;
    }

    public static androidx.appcompat.widget.Toolbar createToolbar(@LayoutRes int toolbarLayoutResource,
                                        ViewGroup parent) {
        androidx.appcompat.widget.Toolbar toolbar = inflateToolbarFromLayout(toolbarLayoutResource, parent);
        toolbar.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return toolbar;
    }

    private static androidx.appcompat.widget.Toolbar inflateToolbarFromLayout(@LayoutRes int toolbarLayoutResource,
                                                    ViewGroup parent
    ) {
        View toolbarView = LayoutInflater.from(parent.getContext())
                .inflate(toolbarLayoutResource, parent, false);

        if (!(toolbarView instanceof androidx.appcompat.widget.Toolbar))
            throw new IllegalStateException("View from layout resource is not Toolbar.");

        return (androidx.appcompat.widget.Toolbar) toolbarView;
    }

    private static void applyConstraints(androidx.appcompat.widget.Toolbar toolbar, ConstraintLayout parent) {

        final int rootId = parent.getId();
        final int toolbarId = toolbar.getId();

        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(parent);

        constraintSet.connect(toolbarId, ConstraintSet.START, rootId, ConstraintSet.START);
        constraintSet.connect(toolbarId, ConstraintSet.TOP, rootId, ConstraintSet.TOP);
        constraintSet.connect(toolbarId, ConstraintSet.END, rootId, ConstraintSet.END);

        constraintSet.constrainWidth(toolbarId, ConstraintSet.MATCH_CONSTRAINT);

        constraintSet.applyTo(parent);
    }
}
