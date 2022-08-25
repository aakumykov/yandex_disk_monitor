package com.github.aakumykov.yandex_disk_monitor.cloud_items.cloud_item_reciclerview;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.all_items_fragment.ItemClickListener;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

import java.util.ArrayList;
import java.util.List;

public class CloudItemAdapter extends RecyclerView.Adapter<CloudItemViewHolder> {

    private final List<CloudItem> mItemList = new ArrayList<>();
    private final Context mContext;
    private final LayoutType mLayoutType;
    private final ItemClickListener mItemClickListener;


    public CloudItemAdapter(Context context, LayoutType layoutType, ItemClickListener itemClickListener) {
        mContext = context;
        mLayoutType = layoutType;
        mItemClickListener = itemClickListener;
    }

    @NonNull @Override
    public CloudItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        @LayoutRes int layoutRes = R.layout.list_item_linear;

        switch (mLayoutType) {
            case LINEAR:
                break;
            case GRID:
            case STAGGERED_GRID:
                layoutRes = R.layout.cloud_item_grid;
                break;
            default:
                EnumUtils.throwUnknownValue(mLayoutType);
        }

        View view = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);

        return new CloudItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CloudItemViewHolder viewHolder, int position) {
        CloudItem cloudItem = mItemList.get(position);
        viewHolder.fill(mContext, cloudItem);
        viewHolder.getItemView().setOnClickListener(v -> mItemClickListener.onItemClicked(cloudItem));
    }

    @Override
    public int getItemCount() {
        return mItemList.size();
    }

    public void setList(List<CloudItem> list) {
        mItemList.clear();
        mItemList.addAll(list);
        notifyDataSetChanged();
    }
}
