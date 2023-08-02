package com.github.aakumykov.yandex_disk_monitor.utils;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.IdRes;
import androidx.annotation.LayoutRes;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;

public class ToolbarCreationHelper {

    public static Toolbar createToolbarForConstraintLayout(@LayoutRes int toolbarLayoutResource,
                                                           ConstraintLayout parent,
                                                           @IdRes final int idOfViewReconnectedToToolbarBottom)
    {
        Toolbar toolbar = inflateToolbarFromLayout(toolbarLayoutResource, parent);
        applyConstraints(toolbar, parent, idOfViewReconnectedToToolbarBottom);
        return toolbar;
    }

    public static Toolbar createToolbar(@LayoutRes int toolbarLayoutResource,
                                        ViewGroup parent) {
        Toolbar toolbar = inflateToolbarFromLayout(toolbarLayoutResource, parent);
        toolbar.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return toolbar;
    }

    private static Toolbar inflateToolbarFromLayout(@LayoutRes int toolbarLayoutResource,
                                                    ViewGroup parent
    ) {
        View toolbarView = LayoutInflater.from(parent.getContext())
                .inflate(toolbarLayoutResource, parent, false);

        if (!(toolbarView instanceof Toolbar))
            throw new IllegalStateException("View from layout resource is not Toolbar.");

        return (Toolbar) toolbarView;
    }

    private static void applyConstraints(Toolbar toolbar,
                                         ConstraintLayout parent,
                                         @IdRes final int idOfViewReconnectedToToolbarBottom) {

        final int rootId = parent.getId();
        final int toolbarId = toolbar.getId();

        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(parent);

        constraintSet.connect(toolbarId, ConstraintSet.START, rootId, ConstraintSet.START);
        constraintSet.connect(toolbarId, ConstraintSet.TOP, rootId, ConstraintSet.TOP);
        constraintSet.connect(toolbarId, ConstraintSet.END, rootId, ConstraintSet.END);

        constraintSet.connect(idOfViewReconnectedToToolbarBottom, ConstraintSet.TOP, toolbarId, ConstraintSet.BOTTOM);

        constraintSet.constrainWidth(toolbarId, ConstraintSet.MATCH_CONSTRAINT);

        constraintSet.applyTo(parent);
    }
}
