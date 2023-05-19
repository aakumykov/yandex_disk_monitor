package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.view_model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.ArrayList;
import java.util.List;

public class PreScrolledList {

    private final List<CloudItem> mList = new ArrayList<>();
    @Nullable public final String startOffsetItemId;

    public PreScrolledList(List<CloudItem> list, @Nullable String startOffsetItemId) {
        mList.addAll(list);
        this.startOffsetItemId = startOffsetItemId;
    }


    public List<CloudItem> getList() {
        return mList;
    }

    public boolean isScrollRequired() {
        return null != startOffsetItemId;
    }


    @NonNull @Override
    public String toString() {
        return "PreScrolledList{" +
                "size: " + mList.size() +
                ", isScrollRequired=" + isScrollRequired() +
                ", mStartOffsetItemId='" + startOffsetItemId + '\'' +
                '}';
    }
}
