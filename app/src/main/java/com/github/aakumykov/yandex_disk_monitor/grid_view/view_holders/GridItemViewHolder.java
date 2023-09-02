package com.github.aakumykov.yandex_disk_monitor.grid_view.view_holders;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DimenRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.ItemType;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.other.SoundStateHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DialogHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.info_helpers.DownloadLinkInfoHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.info_helpers.ImageInfoHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.info_helpers.PreviewInfoHelper;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.RequestCreator;

import java.io.File;

public class GridItemViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = GridItemViewHolder.class.getSimpleName();

    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;

    private final ImageView imageStateView;
    private final ImageView videoStateView;
    private final ImageView previewStateView;
    private final ImageView downloadLinkStateView;
    private final ImageView soundStateView;
    private final ImageView imageView;
    private final TextView titleView;
    private final View videoWatermark;

    @Nullable private CloudItem mCurrentItem;


    public GridItemViewHolder(@NonNull View itemView, PreviewDownloadStarter previewDownloadStarter,
                              SoundCheckerStarter soundCheckerStarter) {
        super(itemView);

        mPreviewDownloadStarter = previewDownloadStarter;
        mSoundCheckerStarter = soundCheckerStarter;

        this.imageStateView = itemView.findViewById(R.id.imageStateView);
        this.videoStateView = itemView.findViewById(R.id.videoStateView);
        this.downloadLinkStateView = itemView.findViewById(R.id.downloadLinkStateView);
        this.previewStateView = itemView.findViewById(R.id.previewStateView);
        this.soundStateView = itemView.findViewById(R.id.soundStateView);

        this.imageView = itemView.findViewById(R.id.imageView);
        this.titleView = itemView.findViewById(R.id.titleView);

        this.videoWatermark = itemView.findViewById(R.id.watermarkVideo);

        this.downloadLinkStateView.setOnClickListener(v -> onDownloadLinkStateClicked());
        this.previewStateView.setOnClickListener(v -> onPreviewStateClicked());
        this.imageStateView.setOnClickListener(v -> onImageStateClicked());
    }

    private void onDownloadLinkStateClicked() {
        if (null != mCurrentItem && OpState.isError(mCurrentItem.getDownloadLinkState()))
            DialogHelper.showText(itemView.getContext(),
                    getString(R.string.DIALOG_TITLE_download_link_error),
                    DownloadLinkInfoHelper.makeDLInfo(mCurrentItem));
    }

    private void onPreviewStateClicked() {
        if (null != mCurrentItem && OpState.isError(mCurrentItem.getPreviewState())) {
            DialogHelper.showText(itemView.getContext(),
                    getString(R.string.DIALOG_TITLE_preview_error),
                    PreviewInfoHelper.makePreviewInfo(mCurrentItem));
        }
    }

    private void onImageStateClicked() {
        if (null != mCurrentItem && OpState.isError(mCurrentItem.getImageState()))
            DialogHelper.showText(itemView.getContext(),
                    getString(R.string.DIALOG_TITLE_image_error),
                    ImageInfoHelper.makeImageInfo(mCurrentItem));
    }


    public View getItemView() {
        return itemView;
    }

    public View getImageStateView() {
        return imageStateView;
    }


    public void fill(CloudItem cloudItem) {

        mCurrentItem = cloudItem;

        displayName(cloudItem.name);

        if (cloudItem.isDir)
            displayAsDir();
        else
            displayAsFile(cloudItem);
    }

    /**
     * Метод вызывается из onViewRecycled() адаптера, дабы остановить загрузку
     * уже не видимых элементов.
     */
    public void release() {
        breakDownloadingPreview();
        mCurrentItem = null;
    }


    private void displayName(String name) {
        titleView.setText(name);
    }

    private void displayAsDir() {
        adjustLayoutForDir();
        hideStateViews();
        cancelImageLoading();
        displayDirIcon();
    }

    private void displayAsFile(CloudItem cloudItem) {
        startDownloadingPreview();
        startCheckingSoundExists();

        showState(cloudItem);
        displayPreview(cloudItem);
        toggleVideoWatermark(cloudItem);
    }

    private void startCheckingSoundExists() {
        if (null != mCurrentItem) {
            if (SoundFileState.UNKNOWN.equals(mCurrentItem.getSoundFileState()))
                mSoundCheckerStarter.checkSoundExists(new SoundFileInfo(mCurrentItem));
        }
    }


    private void startDownloadingPreview() {
        if (null != mCurrentItem && OpState.isIdle(mCurrentItem.getPreviewState()))
            mPreviewDownloadStarter.loadPreviewFor(mCurrentItem);
    }

    private void breakDownloadingPreview() {
        if (null != mCurrentItem)
            mPreviewDownloadStarter.stopLoadingPreview(mCurrentItem);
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
        final OpState videoState = cloudItem.getVideoFileState();
        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        displayLinkState(downloadLinkState);
        displayPreviewState(previewState);
        displayImageState(imageState);

        if (cloudItem.isVideo())
            displayVideoState(videoState);
        else
            hideVideoState();

        displaySoundFileState(soundFileState);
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

    private void displayVideoState(OpState videoState) {
        int imageResource = -1;
        switch (videoState) {
            case IDLE:
                break;
            case SUCCESS:
                imageResource = R.drawable.ic_state_video_exists;
                break;
            case BUSY:
                imageResource = R.drawable.ic_state_video_waiting;
                break;
            case ERROR:
                imageResource = R.drawable.ic_state_video_error;
                break;
            default:
                EnumUtils.throwUnknownValue(videoState);
        }
        if (-1 != imageResource) {
            this.videoStateView.setImageResource(imageResource);
            show(this.videoStateView);
        }
        else
            hideVideoState();
    }

    private void hideVideoState() {
        hide(this.videoStateView);
    }

    private void displaySoundFileState(SoundFileState soundFileState) {
        SoundStateHelper.displaySoundState(soundFileState, soundStateView);
    }


    private void hideStateViews() {
        imageStateView.setImageResource(0);
        downloadLinkStateView.setImageResource(0);
        previewStateView.setImageResource(0);
        soundStateView.setImageResource(0);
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




    private void toggleVideoWatermark(CloudItem cloudItem) {
        if (ItemType.VIDEO.equals(cloudItem.itemType))
            show(videoWatermark);
        else
            hide(videoWatermark);
    }

    private void show(View view) {
        if (null != view)
            view.setVisibility(View.VISIBLE);
    }

    private void hide(View view) {
        if (null != view)
            view.setVisibility(View.GONE);
    }

    private String getString(@StringRes int strRes) {
        return itemView.getResources().getString(strRes);
    }
}
