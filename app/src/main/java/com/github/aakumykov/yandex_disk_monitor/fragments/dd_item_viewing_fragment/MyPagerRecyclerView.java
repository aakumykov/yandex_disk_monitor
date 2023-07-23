package com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class MyPagerRecyclerView extends PagerRecyclerView<CloudItem, BasicViewHolder> {

    private static final String TAG = MyPagerRecyclerView.class.getSimpleName();

    public MyPagerRecyclerView(@NonNull Context context) {
        super(context);
    }

    public MyPagerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public MyPagerRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }


    @Override
    public void onChildViewAttachedToWindow(@NonNull View view) {
        super.onChildViewAttachedToWindow(view);
//        Log.d(TAG, "onChildViewAttachedToWindow(), C: "+currentItem(view)+", N: "+newItem(view));
    }

    @Override
    public void onChildViewDetachedFromWindow(@NonNull View view) {
        super.onChildViewDetachedFromWindow(view);
//        Log.d(TAG, "onChildViewDetachedFromWindow(), C: "+currentItem(view)+", N: "+newItem(view));
    }

    @Override
    protected boolean areListItemsTheSame(CloudItem firstItem, CloudItem secondItem) {
        if (null == firstItem)
            return false;

        if (null == secondItem)
            return false;

        return firstItem.id.equals(secondItem.id);
    }


    private String newItem(View view) {
        return itemNameOrNull(getNewListItem()) + " ["+viewHolderName(view)+"]";
    }

    private String currentItem(View view) {
        return itemNameOrNull(getCurrentListItem()) + " ["+viewHolderName(view)+"]";
    }

    private String itemNameOrNull(CloudItem cloudItem) {
        return (null != cloudItem) ? cloudItem.name : null;
    }

    private String viewHolderName(View view) {
        ViewHolder viewHolder = (ViewHolder) view.getTag(R.id.key_view_holder);
        return viewHolder.getClass().getSimpleName();
    }
}
