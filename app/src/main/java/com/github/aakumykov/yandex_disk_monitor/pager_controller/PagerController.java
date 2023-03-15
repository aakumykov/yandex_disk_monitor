package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.content.Context;
import android.util.Log;

import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.item_view_type_detector.ItemViewTypeDetectorFactory;

import java.util.List;

import javax.annotation.Nullable;

public class PagerController {

    private static final String TAG = PagerController.class.getSimpleName();

    private final Context mContext;
    private final RecyclerView mRecyclerView;
    private final ViewHolderCallback mViewHolderCallback;

    @IntRange(from = RecyclerView.HORIZONTAL, to = RecyclerView.VERTICAL)
    private final int mRecyclerViewOrientation;

    @Nullable private PageChangeListener mPageChangeListener;

    private LinearLayoutManager mLinearLayoutManager;
    private PagerControllerAdapter mAdapter;
    private boolean mFirstRun = true;


    public PagerController(RecyclerView recyclerView, int orientation, ViewHolderCallback viewHolderCallback) {
        mRecyclerView = recyclerView;
        mContext = recyclerView.getContext();
        mViewHolderCallback = viewHolderCallback;
        mRecyclerViewOrientation = orientation;

        prepareLayoutManager();
        prepareAdapter();
        prepareRecyclerView();
    }



    public void displayListFromOffset(final List<CloudItem> list, final String itemId) {
        mAdapter.setList(list);
        preScrollAndDisplay(itemId);
    }

    public void displayList(List<CloudItem> list) {
        mAdapter.setList(list);
        mRecyclerView.setLayoutManager(mLinearLayoutManager);
    }

    public void setPageChangeListener(@NonNull PageChangeListener listener) {
        mPageChangeListener = listener;
    }

    public void unsetPageChangeListener() {
        mPageChangeListener = null;
    }



    private void prepareLayoutManager() {
        mLinearLayoutManager = new LinearLayoutManager(mContext, mRecyclerViewOrientation, false);
    }

    private void prepareAdapter() {
        // FIXME: в конструктор
        ItemViewHolderFactory itemViewHolderFactory = new ItemViewHolderFactory(mContext, mViewHolderCallback);
        ItemViewTypeDetectorFactory viewTypeDetectorFactory = App.getAppComponentStatic().getItemViewTypeDetectorFactory();
        DiffUtil.ItemCallback<CloudItem> diffUtilCallback = prepareDiffUtilCallback();
        mAdapter = new PagerControllerAdapter(diffUtilCallback, viewTypeDetectorFactory, itemViewHolderFactory);
    }

    private DiffUtil.ItemCallback<CloudItem> prepareDiffUtilCallback() {
        return new DiffUtil.ItemCallback<CloudItem>() {
            @Override
            public boolean areItemsTheSame(@NonNull CloudItem oldItem, @NonNull CloudItem newItem) {
                return oldItem.id.equals(newItem.id);
            }

            @Override
            public boolean areContentsTheSame(@NonNull CloudItem oldItem, @NonNull CloudItem newItem) {
                final OpState oldImageOpState = oldItem.getImageState();
                final OpState newImageOpState = newItem.getImageState();

                final OpState oldLinkOpState = oldItem.getDownloadLinkState();
                final OpState newLinkOpState = newItem.getDownloadLinkState();

                if (oldLinkOpState.equals(newLinkOpState)) {
                    return oldImageOpState.equals(newImageOpState);
                } else {
                    return false;
                }
            }
        };
    }

    private void prepareRecyclerView() {
        mRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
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
        new PagerSnapHelper().attachToRecyclerView(mRecyclerView);
    }

    private void preScrollAndDisplay(String itemId) {

        // TODO: корректное сообщение об ошибке
        final int position = mAdapter.getItemPosition(itemId);
        if (-1 == position) {
            Log.e(TAG, "Не найден элемент, который нужно отобразить (с id = "+itemId+")");
            return;
        }

        mLinearLayoutManager.scrollToPosition(position);
        mRecyclerView.setLayoutManager(mLinearLayoutManager);
    }

    private void notifyAboutCurrentItem() {

        final int position = mLinearLayoutManager.findFirstCompletelyVisibleItemPosition();

        if (RecyclerView.NO_POSITION == position) {
            Log.e(TAG, "Позиция текущего полностью видимого элемента не найдена в LinearLayoutManager");
            return;
        }

        if (null != mPageChangeListener)
            mPageChangeListener.onPagerItemChanged(mAdapter.getItemAtPosition(position));
    }


    public interface  PageChangeListener {
        void onPagerItemChanged(CloudItem cloudItem);
    }
}
