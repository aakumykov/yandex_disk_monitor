package com.github.aakumykov.yandex_disk_monitor.grid_view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.grid_view.view_holders.GridItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.LongClickUpDownTouchListener;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;

import java.util.ArrayList;
import java.util.List;

public class ItemsGridAdapter extends RecyclerView.Adapter<GridItemViewHolder> {

    private final List<CloudItem> mList = new ArrayList<>();
    private final Context mContext;
    private final LongClickUpDownTouchListener.Callbacks<CloudItem> mCallbacks;

    public ItemsGridAdapter(Context context,
                            LongClickUpDownTouchListener.Callbacks<CloudItem> callbacks
    ) {
        mContext = context;
        mCallbacks = callbacks;
    }


    @NonNull @Override
    public GridItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        final View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.grid_item, parent, false);
        PreviewDownloadStarter previewDownloadStarter = App.getAppComponentStatic().getPreviewDownloadingStarter();
        return new GridItemViewHolder(itemView, previewDownloadStarter);
    }

    @Override
    public void onBindViewHolder(@NonNull GridItemViewHolder holder, int position) {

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
        notifyDataSetChanged();
    }


    private void addInteractionListeners(GridItemViewHolder holder, CloudItem cloudItem) {
        holder.getItemView().setOnTouchListener(new LongClickUpDownTouchListener<>(mContext, cloudItem, mCallbacks));
    }

    private void removeInteractionListeners(GridItemViewHolder holder) {
        holder.getItemView().setOnTouchListener(null);
    }

}
