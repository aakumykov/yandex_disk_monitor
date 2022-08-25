package com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.main_activity.ImageItem;
import com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.list_items.ListItem;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.subjects.PublishSubject;
import io.reactivex.subjects.Subject;

public class ListAdapter extends RecyclerView.Adapter<ItemViewHolder> {

    private final List<ListItem> mItemList = new ArrayList<>();
    private final PublishSubject<ListItem> mClickSubject = PublishSubject.create();
    private final Drawable mImagePlaceholder;

    public ListAdapter(Context context) {
        mImagePlaceholder = ResourcesCompat.getDrawable(
                context.getResources(),
                R.drawable.ic_image_placeholder,
                context.getTheme());
    }

    @NonNull @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_linear, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {

        ListItem currentItem = mItemList.get(position);

        holder.titleView.setText(currentItem.getName());

        switch (currentItem.getType()) {
            case DIR:
                holder.imageView.setImageResource(R.drawable.ic_dir);
                break;

            case FILE:
                holder.imageView.setImageResource(R.drawable.ic_file);
                break;

            case IMAGE:
                Picasso.get()
                        .load(((ImageItem) currentItem).getPreviewURL())
                        .placeholder(mImagePlaceholder)
                        .error(R.drawable.ic_image_error)
                        .into(holder.imageView);
                break;

            case PARENT_DIR:
                holder.imageView.setImageResource(R.drawable.ic_parent_dir);
                break;

            default:
                throw new IllegalArgumentException("Неизвестный тип: "+currentItem.getType());
        }

        holder.itemView.setOnClickListener(v -> mClickSubject.onNext(currentItem));
    }

    @Override
    public int getItemCount() {
        return mItemList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return mItemList.get(position).getType().ordinal();
    }



    public void setList(List<ListItem> list) {
        mItemList.clear();
        mItemList.addAll(list);
        notifyDataSetChanged();
    }

    public Subject<ListItem> getClicks() {
        return mClickSubject;
    }
}
