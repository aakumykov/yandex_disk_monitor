package com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class MyPagerRecyclerView extends PagerRecyclerView<CloudItem, BasicViewHolder> {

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
    protected boolean areListItemsTheSame(@Nullable CloudItem firstItem,
                                          @NonNull CloudItem secondItem) {
        return null != firstItem && firstItem.id.equals(secondItem.id);
    }
}
