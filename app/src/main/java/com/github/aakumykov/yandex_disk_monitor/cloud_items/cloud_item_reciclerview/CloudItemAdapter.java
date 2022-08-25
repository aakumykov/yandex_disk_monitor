package com.github.aakumykov.yandex_disk_monitor.cloud_items.cloud_item_reciclerview;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.RequestCreator;

import java.util.ArrayList;
import java.util.List;

public class CloudItemAdapter extends RecyclerView.Adapter<CloudItemViewHolder> {

    private final List<CloudItem> mItemList = new ArrayList<>();
    private final Drawable mPlaceholderDrawable;
    private final Drawable mErrorDrawable;

    public CloudItemAdapter(Context context) {

        mPlaceholderDrawable = ResourcesCompat.getDrawable(context.getResources(),
                R.drawable.ic_image_placeholder, context.getTheme());

        mErrorDrawable = ResourcesCompat.getDrawable(context.getResources(),
                R.drawable.ic_image_error, context.getTheme());
    }

    @NonNull @Override
    public CloudItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cloud_item_list,
                parent, false);
        return new CloudItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CloudItemViewHolder viewHolder, int position) {

        CloudItem cloudItem = mItemList.get(position);

        viewHolder.setFileName(cloudItem.fileName);

        // Установка картинки
        RequestCreator requestCreator = Picasso.get().load(cloudItem.previewURL);

        if (null != mPlaceholderDrawable)
            requestCreator = requestCreator.placeholder(mPlaceholderDrawable);
        else
            requestCreator = requestCreator.placeholder(R.drawable.ic_image_placeholder);

        if (null != mErrorDrawable)
            requestCreator = requestCreator.error(mErrorDrawable);
        else
            requestCreator = requestCreator.error(R.drawable.ic_image_error);

        requestCreator.into(viewHolder.imageView);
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
