package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;

import io.reactivex.subjects.PublishSubject;
import io.reactivex.subjects.Subject;

public class ItemViewHolder extends RecyclerView.ViewHolder {

    public final TextView titleView;
    public final ImageView imageView;

    private final PublishSubject<ItemViewHolder> mClickSubject = PublishSubject.create();

    public ItemViewHolder(@NonNull View itemView) {
        super(itemView);

        this.titleView = itemView.findViewById(R.id.titleView);
        this.imageView = itemView.findViewById(R.id.imageView);

        this.itemView.setOnClickListener(v -> mClickSubject.onNext(this));
    }

    public Subject<ItemViewHolder> getClicks() {
        return mClickSubject;
    }
}
