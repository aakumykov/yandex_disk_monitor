package com.github.aakumykov.yandex_disk_monitor.page_content_processor;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerRecyclerView;

public class PageContentProcessorHelper {

    private final VideoPageProcessor mVideoPageProcessor;
    private final ImagePageProcessor mImagePageProcessor;

    public PageContentProcessorHelper(ImagePageProcessor imagePageProcessor, VideoPageProcessor videoPageProcessor) {
        mVideoPageProcessor = videoPageProcessor;
        mImagePageProcessor = imagePageProcessor;
    }

    public void preparePage(@NonNull PagerRecyclerView.Page page) {
        if (page.cloudItem.isVideo())
            mVideoPageProcessor.preparePage(page);
        else
            mImagePageProcessor.preparePage(page);
    }

    public void releasePage(@NonNull PagerRecyclerView.Page page) {
        if (page.cloudItem.isVideo())
            mVideoPageProcessor.preparePage(page);
        else
            mImagePageProcessor.preparePage(page);
    }
}
