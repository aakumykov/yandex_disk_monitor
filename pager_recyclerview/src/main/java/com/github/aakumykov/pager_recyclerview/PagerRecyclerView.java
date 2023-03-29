package com.github.aakumykov.pager_recyclerview;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

// TODO: документировать
public class PagerRecyclerView<T> extends RecyclerView implements
        RecyclerView.OnChildAttachStateChangeListener, View.OnAttachStateChangeListener {

    private static final String TAG = PagerRecyclerView.class.getSimpleName();
    @Nullable Callback<T> mCallback;
    @Nullable private Page<T> mCurrentPage;
    @Nullable private Page<T> mNewPage;
    @Nullable private Page<T> mOldPage;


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


    public void setCallback(@NonNull Callback<T> callback) {
        mCallback = callback;
    }

    public void unsetCallback() {
        mCallback = null;
    }


    private void init() {
        addOnAttachStateChangeListener(this);
        addOnChildAttachStateChangeListener(this);
    }


    // onAttachStateChangeListener
    @Override
    public void onViewAttachedToWindow(View v) {
        reportPageChanged();
    }

    @Override
    public void onViewDetachedFromWindow(View v) {

    }


    // onChildAttachStateChangeListener
    // FIXME: избавиться от "первостраничного" коллбека...
    @Override
    public void onChildViewAttachedToWindow(@NonNull View view) {

        if (null == mCurrentPage) {
            mCurrentPage = new Page<>(view, getPayloadFromView(view));
            reportFirstPageAttached();
        } else {
            mNewPage = new Page<>(view, getPayloadFromView(view));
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
        if (null == mCallback)
            return;

        if (null == mCurrentPage)
            return;

        mCallback.onFirstPageAttached(mCurrentPage);
    }

    private void reportPageAttached() {
        if (null == mCallback)
            return;

        if (null == mNewPage)
            return;

        mCallback.onPageAttached(mNewPage);
    }

    private void reportPageDetached() {
        if (null == mCallback)
            return;

        if (null == mOldPage)
            return;

        mCallback.onPageDetached(mOldPage);
    }

    private void reportPageChanged() {
        if (null == mCallback)
            return;

        if (null == mOldPage || null == mCurrentPage)
            return;

        mCallback.onPageChanged(mOldPage, mCurrentPage);
    }


    private boolean isCurrentViewDetached(View view) {
        return (null != mCurrentPage && mCurrentPage.itemView.equals(view));
    }

    private T getPayloadFromView(View view) {
        return (T) view.getTag();
    }


    public interface Callback<T> {
        default void onFirstPageAttached(@NonNull Page<T> page) {}
        default void onPageChanged(@NonNull Page<T> oldPage, @NonNull Page<T> newPage) {}
        default void onPageAttached(@NonNull Page<T> page) {}
        default void onPageDetached(@NonNull Page<T> page) {}
    }
}
