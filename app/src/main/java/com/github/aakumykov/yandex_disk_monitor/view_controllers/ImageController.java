package com.github.aakumykov.yandex_disk_monitor.view_controllers;

import android.content.Context;
import android.view.View;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageViewBinding;
import com.github.aakumykov.yandex_disk_monitor.image_state.ErrorImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.SuccessImageState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.HumorActionGenerator;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ImageController extends DisplayController {

    private FragmentImageViewBinding mBinding;
    private final ImageViewViewModel mViewModel;
    private final HumorActionGenerator mHumorActionGenerator;


    public ImageController(final Context context,
                           final FragmentImageViewBinding binding,
                           final ImageViewViewModel imageViewViewModel,
                           final HumorActionGenerator humorActionGenerator) {
        super(context);
        mBinding = binding;
        mViewModel = imageViewViewModel;
        mHumorActionGenerator = humorActionGenerator;
    }


    public void release() {
        super.release();
        mBinding = null;
    }

    public void onImageStateChanged(@NonNull AbstractState imageState) {

        switch (imageState.getOpState()) {
            case IDLE:
                hideImageError();

                showImageErrorIcon(R.drawable.ic_poker_face);
                showImageErrorMessage(R.string.FRAGMENT_VIEW_nothing_happens);
                showImageActionButton(R.string.FRAGMENT_VIEW_do_anything,
                        R.drawable.ic_humor_action,
                        this::showHumorActionToast);
                break;

            case BUSY:
                hideImageError();

                showImageProgressBar();
                break;

            case SUCCESS:
                hideImageProgressBar();
                hideImageError();

                showImage((SuccessImageState) imageState);
                break;

            case ERROR:
                hideImageProgressBar();

                showImageError((ErrorImageState) imageState);
                break;

            default:
                EnumUtils.throwUnknownValue(imageState.getOpState());
        }
    }


    private void showImageError(ErrorImageState errorImageState) {
        showImageErrorIcon(R.drawable.ic_image_view_image_error);
        showImageErrorMessage(errorImageState.getErrorMessage());
        showImageActionButton(R.string.try_again, R.drawable.ic_refresh, mViewModel::reloadImage);
    }

    private void showImageErrorMessage(TextMessage textMessage) {
        showImageErrorMessage(getString(R.string.error_loading_image, textMessage));
    }

    private void showImageError(@NonNull String errorMsg,
                                @StringRes int buttonTextRes,
                                @DrawableRes int buttonIconRes,
                                @NonNull Runnable buttonClickAction) {
        showImageErrorIcon(R.drawable.ic_image_view_image_error);
        showImageErrorMessage(errorMsg);
        showImageActionButton(buttonTextRes, buttonIconRes, buttonClickAction);
    }

    private void hideImageError() {
        hideImageErrorIcon();
        hideImageErrorMessage();
        hideImageActionButton();
    }


    private void showImage(SuccessImageState successImageState) {

        final String filePath = successImageState.getFilePath();

        final File imageFile = new File(filePath);

        Picasso.get().load(imageFile)
                .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                .into(mBinding.imageView, new Callback() {
                    @Override
                    public void onSuccess() {
                        mBinding.imageView.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onError(Exception e) {
                        mBinding.imageView.setVisibility(View.GONE);

                        showImageError(getString(R.string.error_displaying_image, ExceptionUtils.getErrorMessage(e)),
                                R.string.try_again,
                                R.drawable.ic_refresh,
                                mViewModel::reloadImage);
                    }
                });
    }


    private void showImageProgressBar() {
        mBinding.imageProgressBar.setVisibility(View.VISIBLE);
    }

    private void hideImageProgressBar() {
        mBinding.imageProgressBar.setVisibility(View.GONE);
    }


    private void showImageActionButton(@StringRes int textStringRes,
                                       @DrawableRes int buttonIconRes,
                                       @NonNull Runnable action) {
        mBinding.imageActionButton.setText(textStringRes);
        mBinding.imageActionButton.setIconResource(buttonIconRes);
        mBinding.imageActionButton.setOnClickListener(v -> action.run());
        mBinding.imageActionButton.setVisibility(View.VISIBLE);
    }

    private void hideImageActionButton() {
        mBinding.imageActionButton.setText(null);
        mBinding.imageActionButton.setOnClickListener(null);
        mBinding.imageActionButton.setVisibility(View.GONE);
    }


    private void showImageErrorMessage(@StringRes int strRes) {
        showImageErrorMessage(getString(strRes));
    }

    private void showImageErrorMessage(String text) {
        mBinding.imageErrorMessage.setText(text);
        mBinding.imageErrorMessage.setVisibility(View.VISIBLE);
    }

    private void hideImageErrorMessage() {
        mBinding.imageErrorMessage.setText(null);
        mBinding.imageErrorMessage.setVisibility(View.GONE);
    }


    private void showImageErrorIcon(@DrawableRes int drawableRes) {
        mBinding.imageErrorIcon.setImageResource(drawableRes);
        mBinding.imageErrorIcon.setVisibility(View.VISIBLE);
    }

    private void hideImageErrorIcon() {
        mBinding.imageErrorIcon.setImageDrawable(null);
        mBinding.imageErrorIcon.setVisibility(View.GONE);
    }


    private void showHumorActionToast() {
        showToast(mHumorActionGenerator.getRandomMessage());
    }

}
