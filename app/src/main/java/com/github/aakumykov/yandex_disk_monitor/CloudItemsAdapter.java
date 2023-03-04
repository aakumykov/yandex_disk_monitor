package com.github.aakumykov.yandex_disk_monitor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;

import java.util.ArrayList;
import java.util.List;

public class CloudItemsAdapter extends RecyclerView.Adapter<CloudItemViewHolder> {

    private final List<CloudItem> mList = new ArrayList<>();

    @NonNull @Override
    public CloudItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.image_view, parent, false);
        return new CloudItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CloudItemViewHolder holder, int position) {
        holder.fill(mList.get(position));
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public void setList(List<CloudItem> list) {
        mList.clear();
        mList.addAll(list);
        notifyDataSetChanged();
    }

    public int positionOf(CloudItem cloudItem) {
        return mList.indexOf(cloudItem);
    }
}
