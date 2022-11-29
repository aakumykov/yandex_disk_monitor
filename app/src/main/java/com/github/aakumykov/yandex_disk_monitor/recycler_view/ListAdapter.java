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
    private boolean mIsAuthorized;


    public ListAdapter(Context context,
                       boolean isAuthorized,
                       ItemClickListener itemClickListener) {
        mContext = context;
        mIsAuthorized = isAuthorized;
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

        configureClickListeners(viewHolder, cloudItem);
        showHideRecordButton(viewHolder, cloudItem);
    }

    @Override
    public void onViewRecycled(@NonNull ListItemViewHolder holder) {
        super.onViewRecycled(holder);

        holder.stopLoadingPreview();
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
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

    public void setIsAuthorized(boolean isAuthorized) {
        mIsAuthorized = isAuthorized;
        notifyDataSetChanged();
    }



    private void configureClickListeners(@NonNull ListItemViewHolder viewHolder, CloudItem cloudItem) {
        if (cloudItem.isDir)
            configureClickListenersToDir(viewHolder, cloudItem);
        else
            configureClickListenersToFile(viewHolder, cloudItem);
    }

    private void configureClickListenersToFile(@NonNull ListItemViewHolder viewHolder, CloudItem cloudItem) {
        viewHolder.getItemView().setOnClickListener(v -> mItemClickListener.onItemClicked(cloudItem));

        viewHolder.getRecorderButton().setOnClickListener(v -> mItemClickListener.onRecordClicked(cloudItem));

        viewHolder.getSoundStateView().setOnClickListener(v -> mItemClickListener.onSoundIconClicked(cloudItem));
    }

    private void configureClickListenersToDir(@NonNull ListItemViewHolder viewHolder, CloudItem cloudItem) {
        viewHolder.getRecorderButton().setOnClickListener(null);

        viewHolder.getSoundStateView().setOnClickListener(null);
    }


    private void showHideRecordButton(@NonNull ListItemViewHolder viewHolder, CloudItem cloudItem) {
        if (cloudItem.isDir)
            viewHolder.hideRecordButton();
        else
            if (mIsAuthorized)
                viewHolder.showRecordButton();
            else
                viewHolder.hideRecordButton();
    }

}
