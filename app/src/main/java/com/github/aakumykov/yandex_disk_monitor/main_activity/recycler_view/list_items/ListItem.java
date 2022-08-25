package com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.list_items;

import androidx.annotation.NonNull;

public abstract class ListItem {

    public enum Type {
        DIR,
        PARENT_DIR,
        IMAGE,
        FILE
    }


    private final Type mType;
    private final String mName;
    private String mPath;

    public ListItem(Type type, String name) {
        mType = type;
        mName = name;
    }


    public String getName() {
        return mName;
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
        return "( title: " + mName + ", path: " + mPath + ")";
    }
}
