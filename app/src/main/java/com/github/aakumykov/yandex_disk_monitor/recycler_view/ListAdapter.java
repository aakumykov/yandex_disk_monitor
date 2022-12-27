package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ItemInteractionListener;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomTouchListener;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.InteractionViewModel;

import java.util.ArrayList;
import java.util.List;

public class ListAdapter extends RecyclerView.Adapter<ListItemViewHolder> {

    private final List<CloudItem> mItemList = new ArrayList<>();
    private final Context mContext;
    private final ItemInteractionListener mItemInteractionListener;
    private final InteractionViewModel mInteractionViewModel;
    private final CustomTouchListener mCustomTouchListener;
    private final LifecycleOwner mLifecycleOwner;
    private boolean mIsAuthorized;
    private CloudItem mCurrentCloudItem;


    public ListAdapter(Context context,
                       boolean isAuthorized,
                       ItemInteractionListener itemInteractionListener,
                       InteractionViewModel interactionViewModel,
                       LifecycleOwner lifecycleOwner) {
        mContext = context;
        mIsAuthorized = isAuthorized;
        mItemInteractionListener = itemInteractionListener;
        mInteractionViewModel = interactionViewModel;
        mLifecycleOwner = lifecycleOwner;

        mCustomTouchListener = new CustomTouchListener(false, true, false) {
            @Override
            public void onTouchDown() {
                mItemInteractionListener.onItemTouchedDown(mCurrentCloudItem);
            }

            @Override
            public void onTouchMove() {

            }

            @Override
            public void onTouchUp() {
                mItemInteractionListener.onItemTouchedUp(mCurrentCloudItem);
            }
        };

        mInteractionViewModel.getIsPageInTransition().observe(mLifecycleOwner, this::onPageIsInTransitionChanged);
    }

    private void onPageIsInTransitionChanged(Boolean pageIsInTransition) {
        mCustomTouchListener.   setEnabled(!pageIsInTransition);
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

//        showHideRecordButton(viewHolder, cloudItem);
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
            configureClickListenersForDir(viewHolder, cloudItem);
        else
            configureClickListenersForFile(viewHolder, cloudItem);
    }

    private void configureClickListenersForFile(@NonNull ListItemViewHolder viewHolder, CloudItem cloudItem) {

        mCurrentCloudItem = cloudItem;

        viewHolder.getItemView().setOnClickListener(v -> mItemInteractionListener.onItemClicked(cloudItem));
        viewHolder.getItemView().setOnLongClickListener(v -> mItemInteractionListener.onItemLongClicked(cloudItem));
        viewHolder.getItemView().setOnTouchListener(mCustomTouchListener);
    }

    private void configureClickListenersForDir(@NonNull ListItemViewHolder viewHolder, CloudItem cloudItem) {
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
