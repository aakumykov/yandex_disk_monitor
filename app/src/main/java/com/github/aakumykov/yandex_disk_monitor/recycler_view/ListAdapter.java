package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ItemClickListener;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.ArrayList;
import java.util.List;

public class ListAdapter extends RecyclerView.Adapter<ListItemViewHolder> {

    private final List<CloudItem> mItemList = new ArrayList<>();
    private final Context mContext;
    private final ItemClickListener mItemClickListener;


    public ListAdapter(Context context, ItemClickListener itemClickListener) {
        mContext = context;
        mItemClickListener = itemClickListener;
    }

    @NonNull @Override
    public ListItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.grid_item, parent, false);
        return new ListItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ListItemViewHolder viewHolder, int position) {

        CloudItem cloudItem = mItemList.get(position);

        viewHolder.fill(mContext, cloudItem);

        // Нажатие на иконку статуса картинки
        viewHolder.getImageStateView().setOnClickListener(v -> mItemClickListener.onItemStateClicked(cloudItem));

        // Нажатия на саму картинку
        final View itemView = viewHolder.getItemView();

        if (cloudItem.isDir) {
            itemView.setOnClickListener(null);
            itemView.setOnLongClickListener(null);
        }
        else {
            itemView.setOnClickListener(v -> mItemClickListener.onItemClicked(cloudItem));

            viewHolder.getItemView().setOnLongClickListener(v -> {
                mItemClickListener.onItemLongClicked(cloudItem);
                return true;
            });
        }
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
