package com.github.aakumykov.yandex_disk_monitor.item_view;

public class ViewHolderCreatorsFactory {

    public ViewHolderCreator getViewHolderCreator(int viewType) {
        switch (viewType) {
            case ItemViewType.BUSY:
            case ItemViewType.ERROR:
                return new ViewHolderCreator()
        }
    }
}
