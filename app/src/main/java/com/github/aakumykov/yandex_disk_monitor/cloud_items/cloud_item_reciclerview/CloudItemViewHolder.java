package com.github.aakumykov.yandex_disk_monitor.cloud_items.cloud_item_reciclerview;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.RequestCreator;

public class CloudItemViewHolder extends RecyclerView.ViewHolder {

    private final ImageView imageView;
    @Nullable private final TextView titleView;


    public CloudItemViewHolder(@NonNull View itemView) {
        super(itemView);
        this.imageView = itemView.findViewById(R.id.imageView);
        titleView = itemView.findViewById(R.id.fileNameView);
    }

    public void fill(Context context, CloudItem cloudItem) {

        if (null != titleView)
            titleView.setText(cloudItem.title);

        if (cloudItem.isDir)
            displayAsDir();
        else
            displayAsImage(context, cloudItem);
    }


    private void displayAsDir() {
        imageView.setImageResource(R.drawable.ic_dir);
        imageView.setScaleType(ImageView.ScaleType.CENTER);
    }

    private void displayAsImage(Context context, CloudItem cloudItem) {

        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

        // Установка картинки
        Drawable placeholderDrawable = getDrawable(context, R.drawable.ic_image_placeholder);
        Drawable errorDrawable = getDrawable(context, R.drawable.ic_image_error);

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

        requestCreator.into(imageView);
    }

    private Drawable getDrawable(Context context, @DrawableRes int drawableRes) {
        return ResourcesCompat.getDrawable(context.getResources(),
                R.drawable.ic_image_placeholder, context.getTheme());
    }

    public View getItemView() {
        return itemView;
    }
}
