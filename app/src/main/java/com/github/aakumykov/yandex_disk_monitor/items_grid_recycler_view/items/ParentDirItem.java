package com.github.aakumykov.yandex_disk_monitor.items_grid_recycler_view.items;

public class ParentDirItem extends ListItem {

    public static final String PARENT_DIR_NAME = "..";

    public ParentDirItem(String path) {
        super(Type.PARENT_DIR, PARENT_DIR_NAME);
        setPath(path);
    }
}
