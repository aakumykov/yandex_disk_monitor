package com.github.aakumykov.pager_recyclerview;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.argument_utils.ArgumentUtils;

public class Page<T> {

    @NonNull public final View itemView;
    @NonNull public final T itemPayload;

    public Page(@NonNull View itemView, @NonNull T itemPayload) throws NullPointerException {
        this.itemView = ArgumentUtils.checkNotNull(itemView);
        this.itemPayload = ArgumentUtils.checkNotNull(itemPayload);

    }

    @Override @NonNull
    public String toString() {
        return "Page { itemPayload=" + itemPayload + " }";
    }
}
