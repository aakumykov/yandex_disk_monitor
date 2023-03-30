package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

import javax.annotation.Nullable;

public class PagerController {

    private static final String TAG = PagerController.class.getSimpleName();

    private final Context mContext;
    private final PagerRecyclerView<CloudItem> mPagerRecyclerView;
    private final LinearLayoutManager mLinearLayoutManager;
    private final PagerControllerAdapter mPagerControllerAdapter;

    @Nullable private PageChangeListener mPageChangeListener;
    private final boolean mFirstRun = true;


    public PagerController(PagerRecyclerView<CloudItem> pagerRecyclerView,
                           LinearLayoutManager linearLayoutManager,
                           PagerControllerAdapter pagerControllerAdapter) {

        mPagerRecyclerView = pagerRecyclerView;
        mLinearLayoutManager = linearLayoutManager;
        mPagerControllerAdapter = pagerControllerAdapter;

        mContext = pagerRecyclerView.getContext();

        prepareRecyclerView();
    }



    public void displayListFromOffset(final List<CloudItem> list, final String itemId) {
        mPagerControllerAdapter.setList(list);
        preScrollAndDisplay(itemId);
    }

    public void displayList(List<CloudItem> list) {
        mPagerControllerAdapter.setList(list);
        mPagerRecyclerView.setLayoutManager(mLinearLayoutManager);
    }

    public void setPageChangeListener(@NonNull PageChangeListener listener) {
        mPageChangeListener = listener;
    }

    public void unsetPageChangeListener() {
        mPageChangeListener = null;
    }

    private void prepareRecyclerView() {
        /*mRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (RecyclerView.SCROLL_STATE_IDLE == newState)
                    notifyAboutCurrentItem();
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                // Этот метод нужен лишь при первой загрузке.
                if (mFirstRun) {
                    mFirstRun = false;
                    if (RecyclerView.HORIZONTAL == mRecyclerViewOrientation && 0 == dx)
                        notifyAboutCurrentItem();
                    else if (0 == dy)
                        notifyAboutCurrentItem();
                }
            }
        });
        mRecyclerView.addItemDecoration(new DividerItemDecoration(mContext, mRecyclerViewOrientation));
        mRecyclerView.setAdapter(mAdapter);
        new PagerSnapHelper().attachToRecyclerView(mRecyclerView);*/
    }

    private void preScrollAndDisplay(String itemId) {

        // TODO: корректное сообщение об ошибке
        final int position = mPagerControllerAdapter.findItemPosition(itemId);
        if (-1 == position) {
            Log.e(TAG, "Не найден элемент, который нужно отобразить (с id = "+itemId+")");
            return;
        }

        mLinearLayoutManager.scrollToPosition(position);
        mPagerRecyclerView.setLayoutManager(mLinearLayoutManager);
    }

    private void notifyAboutCurrentItem() {

        final int position = mLinearLayoutManager.findFirstCompletelyVisibleItemPosition();

        if (RecyclerView.NO_POSITION == position) {
            Log.e(TAG, "Позиция текущего полностью видимого элемента не найдена в LinearLayoutManager");
            return;
        }

        if (null != mPageChangeListener)
            mPageChangeListener.onPagerItemChanged(mPagerControllerAdapter.getItemAtPosition(position));
    }


    public interface  PageChangeListener {
        void onPagerItemChanged(CloudItem cloudItem);
    }
}
