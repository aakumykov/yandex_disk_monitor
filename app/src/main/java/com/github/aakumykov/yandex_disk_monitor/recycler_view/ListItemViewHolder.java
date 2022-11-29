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
import com.github.aakumykov.yandex_disk_monitor.enums.SoundState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.RequestCreator;

import java.io.File;

public class ListItemViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = ListItemViewHolder.class.getSimpleName();
    private final ImageView imageStateView;
    private final ImageView previewStateView;
    private final ImageView downloadLinkStateView;
    private final ImageView soundStateView;
    private final ImageView imageView;
    private final TextView titleView;
    private final View recorderButton;

    public ListItemViewHolder(@NonNull View itemView) {
        super(itemView);

        this.imageStateView = itemView.findViewById(R.id.imageStateView);
        this.downloadLinkStateView = itemView.findViewById(R.id.downloadLinkStateView);
        this.previewStateView = itemView.findViewById(R.id.previewStateView);
        this.soundStateView = itemView.findViewById(R.id.soundStateView);

        this.imageView = itemView.findViewById(R.id.imageView);
        this.titleView = itemView.findViewById(R.id.titleView);
        this.recorderButton = itemView.findViewById(R.id.recorderButton);
    }


    public View getItemView() {
        return itemView;
    }

    public View getImageStateView() {
        return imageStateView;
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
        hideStateViews();
        hideRecordButton();
        cancelImageLoading();
        displayDirIcon();
    }

    private void displayAsImage(Context context, CloudItem cloudItem) {
//        adjustLayoutForImage();
        showState(cloudItem);

//        displayPreview(cloudItem);
        loadPreview(cloudItem.previewURL);

        showRecordButton();
//        loadMainImage(cloudItem);
    }

    private void loadPreview(String previewURL) {
//        Picasso.get().load(previewURL).into(imageView);
    }

    public void stopLoadingPreview() {
//        Picasso.get().cancelRequest(imageView);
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

        final OpState downloadLinkState = cloudItem.getDownloadLinkState();
        final OpState previewState = cloudItem.getPreviewState();
        final OpState imageState = cloudItem.getImageState();
        final SoundState soundState = cloudItem.getSoundState();

        displayLinkState(downloadLinkState);
        displayPreviewState(previewState);
        displayImageState(imageState);

        displaySoundState(soundState);
    }

    private void displayLinkState(OpState downloadLinkState) {
        int imageResource = -1;
        switch (downloadLinkState) {
            case IDLE:
            case BUSY:
                imageResource = R.drawable.ic_state_link_no;
                break;
            case SUCCESS:
                imageResource = R.drawable.ic_state_link_yes;
                break;
            case ERROR:
                imageResource = R.drawable.ic_state_link_error;
                break;
            default:
                EnumUtils.throwUnknownValue(downloadLinkState);
        }
        this.downloadLinkStateView.setImageResource(imageResource);
    }

    private void displayPreviewState(OpState previewState) {
        int imageResource = -1;
        switch (previewState) {
            case IDLE:
            case BUSY:
                imageResource = R.drawable.ic_state_preview_no;
                break;
            case SUCCESS:
                imageResource = R.drawable.ic_state_preview_yes;
                break;
            case ERROR:
                imageResource = R.drawable.ic_state_preview_error;
                break;
            default:
                EnumUtils.throwUnknownValue(previewState);
        }
        this.previewStateView.setImageResource(imageResource);
    }

    private void displayImageState(OpState imageState) {
        int imageResource = -1;
        switch (imageState) {
            case IDLE:
            case BUSY:
                imageResource = R.drawable.ic_state_image_no;
                break;
            case SUCCESS:
                imageResource = R.drawable.ic_state_image_yes;
                break;
            case ERROR:
                imageResource = R.drawable.ic_state_image_error;
                break;
            default:
                EnumUtils.throwUnknownValue(imageState);
        }
        this.imageStateView.setImageResource(imageResource);
    }

    private void displaySoundState(SoundState soundState) {
        int imageResource = -1;
        switch (soundState) {
            case UNKNOWN:
                // Значёк будет скрыт.
                break;

            case CHECKING_NOW:
                imageResource = R.drawable.ic_sound_checking_now;
                break;

            case CHECKING_ERROR:
                imageResource = R.drawable.ic_sound_checking_error;
                break;

            case EXISTS_REMOTELY:
                imageResource = R.drawable.ic_sound_exists;
                break;

            case EXISTS_LOCALLY:
            case NOT_EXISTS_REMOTELY:
            case NOT_EXISTS_LOCALLY:
                // Значёк будет скрыт...
                break;

            case DOWNLOADING_NOW:
                imageResource = R.drawable.ic_sound_downloading_now;
                break;

            case DOWNLOADING_ERROR:
                imageResource = R.drawable.ic_sound_downloading_error;
                break;

            case UPLOADING_NOW:
                imageResource = R.drawable.ic_sound_uploading_now;
                break;

            case UPLOADING_ERROR:
                imageResource = R.drawable.ic_sound_uploading_error;
                break;

            default:
                EnumUtils.throwUnknownValue(soundState);
        }

        if (-1 == imageResource) {
            this.soundStateView.setVisibility(View.GONE);
        }
        else {
            this.soundStateView.setImageResource(imageResource);
            this.soundStateView.setVisibility(View.VISIBLE);
        }
    }


    private void hideStateViews() {
        imageStateView.setImageResource(0);
        downloadLinkStateView.setImageResource(0);
        previewStateView.setImageResource(0);
        soundStateView.setImageResource(0);
    }

    void showRecordButton() {
        recorderButton.setVisibility(View.VISIBLE);
    }

    void hideRecordButton() {
        recorderButton.setVisibility(View.GONE);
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

    public View getSoundStateView() {
        return soundStateView;
    }

    public View getRecorderButton() {
        return recorderButton;
    }

}
