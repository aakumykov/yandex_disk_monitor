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

    private final List<ListItem> mList = new ArrayList<>();
    private final PublishSubject<ListItem> mClickSubject = PublishSubject.create();

    @NonNull @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_linear, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {

        ListItem listItem = mList.get(position);

        holder.titleView.setText(listItem.getTitle());

        holder.imageView.setImageResource(
                listItem.isDir() ?
                        R.drawable.ic_folder :
                        R.drawable.ic_file
        );


        holder.getClicks()
                .map(itemViewHolder -> listItem)
                .subscribe(mClickSubject);
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return mList.get(position).getType().ordinal();
    }



    public void setList(List<ListItem> listItems) {
        mList.clear();
        mList.addAll(listItems);
        notifyDataSetChanged();
    }

    public Subject<ListItem> getClicks() {
        return mClickSubject;
    }
}
