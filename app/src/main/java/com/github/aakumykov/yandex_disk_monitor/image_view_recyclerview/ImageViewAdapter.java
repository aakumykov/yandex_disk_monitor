package com.github.aakumykov.yandex_disk_monitor.image_view_recyclerview;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ImageViewAdapter extends RecyclerView.Adapter<ImageViewHolder> {

    private final List<CloudItem> mList = new ArrayList<>();

    @NonNull @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ImageViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.image_view, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        holder.fill(mList.get(position));
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public void appendList(final List<CloudItem> insertedList) {
        final int startPosition = mList.size();
        mList.addAll(insertedList);
        notifyItemRangeInserted(startPosition, insertedList.size());
    }

    public void setList(List<CloudItem> cloudItemList) {
        mList.clear();
        mList.addAll(cloudItemList);
        notifyDataSetChanged();
    }

    @Nullable
    public CloudItem getItemById(@NonNull String id) throws IllegalStateException {

        final List<CloudItem> list =  mList.stream().filter(new Predicate<CloudItem>() {
            @Override
            public boolean test(CloudItem cloudItem) {
                return id.equals(cloudItem.id);
            }
        }).collect(Collectors.toList());

        if (0 == list.size())
            return null;
        else if (list.size() > 1)
            throw new IllegalStateException("В списке больше одной "+CloudItem.class.getSimpleName()+" с id="+id);
        else
            return list.get(0);
    }

    public int positionOf(@NonNull CloudItem cloudItem) {
        return mList.indexOf(cloudItem);
    }
}
