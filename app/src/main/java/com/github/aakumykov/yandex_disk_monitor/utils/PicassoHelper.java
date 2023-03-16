package com.github.aakumykov.yandex_disk_monitor.utils;

import android.net.Uri;
import android.widget.ImageView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.squareup.picasso.Picasso;

import java.io.File;

public class PicassoHelper {

    public static void showImage(ImageView imageView, String filePath) {
        File file = new File(filePath);
        Picasso.get().load(Uri.fromFile(file))
                .error(R.drawable.ic_image_error)
                .into(imageView);
    }
}
