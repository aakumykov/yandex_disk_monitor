package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.ListItem;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.subjects.PublishSubject;
import io.reactivex.subjects.Subject;

public class ListAdapter extends RecyclerView.Adapter<ItemViewHolder> {

    private final List<ListItem> mItemList = new ArrayList<>();
    private final PublishSubject<ListItem> mClickSubject = PublishSubject.create();

    @NonNull @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_linear, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {

        ListItem currentItem = mItemList.get(position);

        holder.titleView.setText(currentItem.getTitle());

        switch (currentItem.getType()) {
            case DIR:
                holder.imageView.setImageResource(R.drawable.ic_dir);
                break;
            case FILE:
                holder.imageView.setImageResource(R.drawable.ic_file);
                break;
            case PARENT_DIR:
                holder.imageView.setImageResource(R.drawable.ic_parent_dir);
                break;
            default:
                throw new IllegalArgumentException("Неизвестный тип: "+currentItem.getType());
        }


        /*holder.getClicks()
                .map(itemViewHolder -> listItem)
                .subscribe(mClickSubject);*/

        holder.itemView.setOnClickListener(v -> {
            mClickSubject.onNext(currentItem);
        });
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
