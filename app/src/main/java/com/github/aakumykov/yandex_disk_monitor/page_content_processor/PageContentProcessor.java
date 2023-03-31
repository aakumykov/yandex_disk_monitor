package com.github.aakumykov.yandex_disk_monitor.page_content_processor;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerRecyclerView;

public abstract class PageContentProcessor {

    public abstract void preparePage(@NonNull PagerRecyclerView.Page page);
    public abstract void releasePage(@NonNull PagerRecyclerView.Page page);
}
