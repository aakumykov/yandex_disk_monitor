package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DimenRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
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

    public View getItemView() {
        return itemView;
    }

    public void fill(Context context, CloudItem cloudItem) {

        if (null != titleView)
            titleView.setText(cloudItem.name);

        if (cloudItem.isDir)
            displayAsDir(context);
        else
            displayAsImage(context, cloudItem);
    }


    private void displayAsDir(Context context) {

        Picasso.get().cancelRequest(imageView);

        imageView.setImageResource(R.drawable.ic_dir);
        imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

        int padding = getDimen(context, R.dimen.dir_padding_grid_mode);
        imageView.setPadding(padding,padding,padding,padding);
    }

    private void displayAsImage(Context context, CloudItem cloudItem) {

        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

        int padding = getDimen(context, R.dimen.image_padding_grid_mode);
        imageView.setPadding(padding,padding,padding,padding);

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

    private int getDimen(Context context, @DimenRes int dimenRes) {
        return (int) context.getResources().getDimension(dimenRes);
    }

    private Drawable getDrawable(Context context, @DrawableRes int drawableRes) {
        return ResourcesCompat.getDrawable(context.getResources(),
                R.drawable.ic_image_placeholder, context.getTheme());
    }
}
