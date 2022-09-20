package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DimenRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.RequestCreator;

import java.io.File;

public class CloudItemViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = CloudItemViewHolder.class.getSimpleName();
    private final ImageView stateView;
    private final ImageView imageView;
    private final TextView titleView;

    public CloudItemViewHolder(@NonNull View itemView) {
        super(itemView);
        this.stateView = itemView.findViewById(R.id.stateView);
        this.imageView = itemView.findViewById(R.id.imageView);
        this.titleView = itemView.findViewById(R.id.titleView);
    }


    public View getItemView() {
        return itemView;
    }

    public View getStateView() {
        return stateView;
    }


    public void fill(Context context, CloudItem cloudItem) {

        titleView.setText(cloudItem.name);

        if (cloudItem.isDir)
            displayAsDir(context);
        else
            displayAsImage(context, cloudItem);
    }


    private void displayAsDir(Context context) {
        adjustLayoutForDir();
        hideStateImage();
        cancelImageLoading();
        displayDirIcon();
    }

    private void displayAsImage(Context context, CloudItem cloudItem) {
//        adjustLayoutForImage();
        showState(cloudItem);
        displayPreview(cloudItem);
//        loadMainImage(cloudItem);
    }


    // Картинка предпросмотра
    private void displayPreview(CloudItem cloudItem) {

        switch (cloudItem.getPreviewState()) {
            case IDLE:
                displayPreviewIDLE();
                break;
            case BUSY:
                displayPreviewWaiting();
                break;
            case ERROR:
                displayPreviewError();
                break;
            case SUCCESS:
                displayPreviewImage(cloudItem);
                break;
            default:
                EnumUtils.throwUnknownValue(cloudItem.getPreviewState());
        }
    }

    private void displayPreviewIDLE() {
        imageView.setImageResource(R.drawable.ic_image_placeholder);
    }

    private void displayPreviewWaiting() {
        imageView.setImageResource(R.drawable.ic_preview_waiting);
    }

    private void displayPreviewError() {
        imageView.setImageResource(R.drawable.ic_image_error);
    }

    private void displayPreviewImage(CloudItem cloudItem) {

        String previewFilePath = cloudItem.getPreviewFilePath();
        File previewFile = (null != previewFilePath) ? new File(previewFilePath) : null;

        if (null != previewFile)
            Picasso.get()
                    .load(previewFile)
                    .into(imageView, new Callback() {
                        @Override
                        public void onSuccess() {

                        }

                        @Override
                        public void onError(Exception e) {
                            displayPreviewError();
                            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                        }
                    });
    }


    private void showState(CloudItem cloudItem) {

        OpState linkState = cloudItem.getDownloadLinkState();
        OpState imageState = cloudItem.getImageState();

        OpState commonItemState = (OpState.isIdle(imageState)) ?
                linkState : imageState;

        switch (commonItemState) {
            case IDLE:
                stateView.setImageResource(R.drawable.ic_state_cloud);
                break;
            case BUSY:
                stateView.setImageResource(R.drawable.ic_state_waiting);
                break;
            case SUCCESS:
                stateView.setImageResource(R.drawable.ic_state_local);
                break;
            case ERROR:
                stateView.setImageResource(R.drawable.ic_state_error);
                break;
            default:
                EnumUtils.throwUnknownValue(commonItemState);
        }
    }

    private void hideStateImage() {
        stateView.setImageResource(0);
    }


    private void adjustLayoutForDir() {
        imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int padding = getDimen(imageView.getContext(), R.dimen.dir_padding_grid_mode);
        imageView.setPadding(padding,padding,padding,padding);
    }

    private void adjustLayoutForImage() {
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

        int padding = getDimen(imageView.getContext(), R.dimen.image_padding_grid_mode);
        imageView.setPadding(padding,padding,padding,padding);
    }


    private void loadMainImage(CloudItem cloudItem) {

        final Context context = imageView.getContext();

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

    private void cancelImageLoading() {
        Picasso.get().cancelRequest(imageView);
    }

    private void displayDirIcon() {
        imageView.setImageResource(R.drawable.ic_dir);
    }


    private int getDimen(Context context, @DimenRes int dimenRes) {
        return (int) context.getResources().getDimension(dimenRes);
    }

    private Drawable getDrawable(Context context, @DrawableRes int drawableRes) {
        return ResourcesCompat.getDrawable(context.getResources(),
                R.drawable.ic_image_placeholder, context.getTheme());
    }
}
