package com.github.aakumykov.yandex_disk_monitor.cloud_items.cloud_item_reciclerview;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.RequestCreator;

import java.util.ArrayList;
import java.util.List;

public class CloudItemAdapter extends RecyclerView.Adapter<CloudItemViewHolder> {

    private final List<CloudItem> mItemList = new ArrayList<>();
    private final Context mContext;
    private final LayoutType mLayoutType;

    public CloudItemAdapter(Context context, LayoutType layoutType) {
        mContext = context;
        mLayoutType = layoutType;
    }

    @NonNull @Override
    public CloudItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        @LayoutRes int layoutRes = R.layout.list_item_linear;

        switch (mLayoutType) {
            case LINEAR:
                break;
            case GRID:
            case STAGGERED_GRID:
                layoutRes = R.layout.cloud_item_grid;
                break;
            default:
                EnumUtils.throwUnknownValue(mLayoutType);
        }

        View view = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);

        return new CloudItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CloudItemViewHolder viewHolder, int position) {

        CloudItem cloudItem = mItemList.get(position);

        viewHolder.setFileName(cloudItem.title);

        // Установка картинки
        Drawable placeholderDrawable = ResourcesCompat.getDrawable(mContext.getResources(),
                R.drawable.ic_image_placeholder, mContext.getTheme());

        Drawable errorDrawable = ResourcesCompat.getDrawable(mContext.getResources(),
                R.drawable.ic_image_error, mContext.getTheme());

        RequestCreator requestCreator = Picasso.get().load(cloudItem.previewURL);

        // Картинка-заглушка
        if (null != placeholderDrawable)
            requestCreator.placeholder(placeholderDrawable);
        else
            requestCreator.placeholder(R.drawable.ic_image_placeholder);

        // Картинка для ошибки
        if (null != errorDrawable)
            requestCreator.error(errorDrawable);
        else
            requestCreator.error(R.drawable.ic_image_error);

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
