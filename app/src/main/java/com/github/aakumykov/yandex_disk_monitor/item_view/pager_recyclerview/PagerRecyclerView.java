package com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview;


import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.argument_utils.ArgumentUtils;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

/**
 * RecyclerView, сообщающий о смене "страницы" (а также о загрузке начальной страницы)
 * через коллбеки. При смене страницы аргументами выступают новая и предыдущая "страницы"
 * (класс {@see PagerRecyclerView.Page}), при загрузке первой один аргумент - текущая "страница".
 *
 * Для правильного функционирования разметка должна быть организована в виде листалки (pager-а):
 * элемент на весь экран, применён PagerSnapHelper.
 */
public class PagerRecyclerView extends RecyclerView implements
        RecyclerView.OnChildAttachStateChangeListener, View.OnAttachStateChangeListener {

    private static final String TAG = PagerRecyclerView.class.getSimpleName();
    @Nullable PageChangeCallback mPageChangeCallback;
    @Nullable private Page<BasicViewHolder> mCurrentPage;
    @Nullable private Page<BasicViewHolder> mNewPage;
    @Nullable private Page<BasicViewHolder> mOldPage;


    public PagerRecyclerView(@NonNull Context context) {
        super(context);
        init();
    }

    public PagerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PagerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    public void setPageChangeCallback(@NonNull PageChangeCallback pageChangeCallback) {
        mPageChangeCallback = pageChangeCallback;
    }

    public void unsetCallback() {
        mPageChangeCallback = null;
    }


    private void init() {
        addOnAttachStateChangeListener(this);
        addOnChildAttachStateChangeListener(this);
    }


    @Override
    public void onViewAttachedToWindow(View v) {
//        reportPageChanged();
    }

    @Override
    public void onViewDetachedFromWindow(View v) {

    }


    // FIXME: избавиться от "первостраничного" коллбека...
    @Override
    public void onChildViewAttachedToWindow(@NonNull View view) {

        // Исправление ошибки отображения этого класса в редакторе разметки.
        if (view.isInEditMode())
            return;

        if (null == mCurrentPage) {
            mCurrentPage = new Page<>(getViewHolderFromView(view), getCloudItemFromView(view));
            reportFirstPageAttached();
        } else {
            mNewPage = new Page<>(getViewHolderFromView(view), getCloudItemFromView(view));
            reportPageAttached();
        }
    }

    @Override
    public void onChildViewDetachedFromWindow(@NonNull View view) {

        if (isCurrentViewDetached(view)) {
            mOldPage = mCurrentPage;
            mCurrentPage = mNewPage;
            mNewPage = null;
            reportPageDetached();
            reportPageChanged();
        } else {
            mNewPage = null;
            reportPageDetached();
        }
    }


    private void reportFirstPageAttached() {

        if (null == mPageChangeCallback)
            return;

        if (null == mCurrentPage)
            return;

        Log.d(TAG, "reportFirstPageAttached(), "+mCurrentPage);

        mPageChangeCallback.onFirstPageAttached(mCurrentPage);
    }

    private void reportPageAttached() {

        if (null == mPageChangeCallback)
            return;

        if (null == mNewPage)
            return;

        Log.d(TAG, "reportPageAttached(), "+mNewPage);

        mPageChangeCallback.onPageAttached(mNewPage);
    }

    private void reportPageDetached() {

        if (null == mPageChangeCallback)
            return;

        if (null == mOldPage)
            return;

        Log.d(TAG, "reportPageDetached(), "+mOldPage);

        mPageChangeCallback.onPageDetached(mOldPage);
    }

    private void reportPageChanged() {

        if (null == mPageChangeCallback)
            return;

        if (null == mOldPage || null == mCurrentPage)
            return;

        Log.d(TAG, "reportPageChanged(), "+mOldPage+" --> "+mNewPage);

        mPageChangeCallback.onPageChanged(mOldPage, mCurrentPage);
    }


    private boolean isCurrentViewDetached(View view) {
        return (null != mCurrentPage && mCurrentPage.itemViewHolderIs(view));
    }

    private CloudItem getCloudItemFromView(View view) {
        return (CloudItem) view.getTag(R.id.key_view_holder_payload);
    }

    private <T> T getViewHolderFromView(View view) {
        return (T) view.getTag(R.id.key_view_holder);
    }


    public interface PageChangeCallback {
        default void onFirstPageAttached(@NonNull Page<BasicViewHolder> page) {}
        default void onPageChanged(@NonNull Page<BasicViewHolder> oldPage, @NonNull Page<BasicViewHolder> newPage) {}
        default void onPageAttached(@NonNull Page<BasicViewHolder> page) {}
        default void onPageDetached(@NonNull Page<BasicViewHolder> page) {}
    }


    public static class Page<T> {

        @NonNull public final T itemViewHolder;
        @NonNull public final CloudItem cloudItem;

        public Page(@NonNull T itemViewHolder, @NonNull CloudItem cloudItem) throws NullPointerException {
            this.itemViewHolder = ArgumentUtils.checkNotNull(itemViewHolder);
            this.cloudItem = ArgumentUtils.checkNotNull(cloudItem);

        }

        public boolean itemViewHolderIs(@NonNull View view) {
            return itemViewHolder.equals(view);
        }

        @NonNull @Override
        public String toString() {
            return Page.class.getSimpleName() + " { " + cloudItem.name + " }";
        }
    }
}