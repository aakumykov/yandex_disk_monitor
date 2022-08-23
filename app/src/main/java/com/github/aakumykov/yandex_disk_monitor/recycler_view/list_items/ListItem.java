package com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items;

public abstract class ListItem {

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

    public boolean isDir() {
        return Type.DIR.equals(mType);
    }

    public String getPath() {
        return mPath;
    }

    public void setPath(String path) {
        mPath = path;
    }

    public enum Type {
        DIR,
        FILE
    }
}
