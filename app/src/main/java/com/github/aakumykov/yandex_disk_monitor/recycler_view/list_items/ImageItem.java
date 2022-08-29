package com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items;

public class ImageItem extends ListItem {

    private final String mPreviewURL;

    public ImageItem(String name, String previewURL) {
        super(Type.IMAGE, name);
        mPreviewURL = previewURL;
    }

    public String getPreviewURL() {
        return mPreviewURL;
    }
}
