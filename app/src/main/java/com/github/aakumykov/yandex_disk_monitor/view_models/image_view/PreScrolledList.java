package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.ArrayList;
import java.util.List;

public class PreScrolledList {

    private final List<CloudItem> mList = new ArrayList<>();
    public String mStartOffsetItemId;

    public PreScrolledList(List<CloudItem> list, @Nullable String startOffsetItemId) {
        mList.addAll(list);
        mStartOffsetItemId = startOffsetItemId;
    }


    public boolean isScrollRequired() {
        return null != mStartOffsetItemId;
    }


    public void setList(List<CloudItem> list) {
        mList.clear();
        mList.addAll(list);
    }

    public List<CloudItem> getList() {
        return mList;
    }


    public void setStartOffsetItemId(String startOffsetItemId) {
        mStartOffsetItemId = startOffsetItemId;
    }

    public String getStartOffsetItemId() {
        return mStartOffsetItemId;
    }

    @Override
    public String toString() {
        return "PreScrolledList{" +
                "size: " + mList.size() +
                ", isScrollRequired=" + isScrollRequired() +
                ", mStartOffsetItemId='" + mStartOffsetItemId + '\'' +
                '}';
    }
}
