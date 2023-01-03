package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.InteractionViewModel;

import java.util.ArrayList;
import java.util.List;

public class ListAdapter2 extends RecyclerView.Adapter<ListItemViewHolder> {

    private final InteractionViewModel mInteractionViewModel;
    private final List<CloudItem> mList = new ArrayList<>();

    public ListAdapter2(InteractionViewModel interactionViewModel) {
        mInteractionViewModel = interactionViewModel;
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
            removeClickListeners(holder);
        else
            addClickListeners(holder, cloudItem);
    }

    private void addClickListeners(ListItemViewHolder holder, CloudItem cloudItem) {
        holder.getItemView().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mInteractionViewModel.onItemClicked(cloudItem);
            }
        });
    }

    private void removeClickListeners(ListItemViewHolder holder) {
        holder.getItemView().setOnClickListener(null);
        holder.getItemView().setOnLongClickListener(null);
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
}
