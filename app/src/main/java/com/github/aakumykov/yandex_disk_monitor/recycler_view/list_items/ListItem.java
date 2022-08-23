package com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items;

import androidx.annotation.NonNull;

public abstract class ListItem {

    public enum Type {
        DIR,
        PARENT_DIR,
        FILE
    }


    private final Type mType;
    private final String mTitle;
    private String mPath;

    public ListItem(Type type, String title) {
        mType = type;
        mTitle = title;
    }


    public String getTitle() {
        return mTitle;
    }

    public Type getType() {
        return mType;
    }


    public String getPath() {
        return mPath;
    }

    public void setPath(String path) {
        mPath = path;
    }


    public boolean isDir() {
        return Type.DIR.equals(mType) || Type.PARENT_DIR.equals(mType);
    }


    @NonNull @Override
    public String toString() {
        return "( title: " + mTitle + ", path: " + mPath + ")";
    }
}
