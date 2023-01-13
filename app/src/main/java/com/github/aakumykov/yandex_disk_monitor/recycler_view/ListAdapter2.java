package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.LongClickUpDownTouchListener;

import java.util.ArrayList;
import java.util.List;

public class ListAdapter2 extends RecyclerView.Adapter<ListItemViewHolder> {

    private final List<CloudItem> mList = new ArrayList<>();
    private final Context mContext;
    private final LongClickUpDownTouchListener.Callbacks<CloudItem> mCallbacks;

    public ListAdapter2(Context context,
                        LongClickUpDownTouchListener.Callbacks<CloudItem> callbacks
    ) {
        mContext = context;
        mCallbacks = callbacks;
    }


    @NonNull @Override
    public ListItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        final View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.grid_item, parent, false);
        return new ListItemViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ListItemViewHolder holder, int position) {
        final CloudItem cloudItem = mList.get(position);
        holder.fill(cloudItem);

        // TODO: переделать это в наследование
        if (cloudItem.isDir)
            removeInteractionListeners(holder);
        else
            addInteractionListeners(holder, cloudItem);
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }


    public void setList(List<CloudItem> list) {
        mList.clear();
        mList.addAll(list);
        notifyItemRangeInserted(0, list.size());
    }


    private void addInteractionListeners(ListItemViewHolder holder, CloudItem cloudItem) {
        holder.getItemView().setOnTouchListener(new LongClickUpDownTouchListener<>(mContext, cloudItem, mCallbacks));
    }

    private void removeInteractionListeners(ListItemViewHolder holder) {
        holder.getItemView().setOnTouchListener(null);
    }

}
