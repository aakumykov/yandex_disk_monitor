package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageView2Binding;
import com.github.aakumykov.yandex_disk_monitor.image_state.SuccessImageState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.other.HumorActionGenerator;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewVM2;
import com.squareup.picasso.Callback;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.Picasso;

public class ImageViewFragment2 extends BasicFragment implements HasCustomTitle {

    public static final String ITEM_ID = "ITEM_ID";
    private FragmentImageView2Binding mBinding;
    private ImageViewVM2 mViewModel;
    private Navigator mNavigator;
    private HumorActionGenerator mHumorActionGenerator;

    public static ImageViewFragment2 create() {
        return new ImageViewFragment2();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mBinding = FragmentImageView2Binding.inflate(inflater, container, false);
        mNavigator = (Navigator) requireActivity();
        mHumorActionGenerator = new HumorActionGenerator(requireContext());

        prepareViewModel();

        if (null == savedInstanceState)
            startWork();

        return mBinding.getRoot();
    }

    private void startWork() {
        Bundle arguments = getArguments();

        if (null == arguments)
            throw new IllegalArgumentException("Fragment arguments is null");

        String itemId = arguments.getString(ITEM_ID);
        if (null == itemId) {
            showToast(R.string.error_there_is_no_item_id);
            return;
        }

        setIdToViewModel(itemId);
        subscribeToViewModel();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }

    private void prepareViewModel() {
        mViewModel = new ViewModelProvider(requireActivity(), daggerViewModelsFactory()).get(ImageViewVM2.class);
    }

    private void setIdToViewModel(String itemId) {
        mViewModel.setItemId(itemId);
    }

    private void subscribeToViewModel() {
        mViewModel.getImageState().observe(getViewLifecycleOwner(), this::onNewImageState);
    }



    private void onNewImageState(AbstractState imageState) {

        switch (imageState.getOpState()) {
            case IDLE:
                hideImage();
                hideImageProgressBar();

                showImageMessage(R.string.FRAGMENT_VIEW_nothing_happens);
                showImageActionButton(R.string.FRAGMENT_VIEW_do_anything, this::showHumorActionToast);
                break;

            case BUSY:
                hideImageMessage();
                hideImageActionButton();

                showImageProgressBar();
                break;

            case SUCCESS:
                hideImageProgressBar();
                hideImageMessage();
                hideImageActionButton();

                showImage((SuccessImageState) imageState);
                break;

            case ERROR:
                hideImageProgressBar();

                showImageMessage(R.string.error_loading_image);
                showImageActionButton(R.string.try_again, this::reloadImage);
                break;

            default:
                EnumUtils.throwUnknownValue(imageState.getOpState());
        }
    }

    private void reloadImage() {

    }

    private void showImage(SuccessImageState successImageState) {
        Picasso.get().load(successImageState.getFilePath())
                .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                .into(mBinding.imageView, new Callback() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onError(Exception e) {

                    }
                });
    }

    private void hideImage() {
        mBinding.imageView.setVisibility(View.GONE);
    }


    /*private void showImageError(ErrorImageState imageStateError) {
        showErrorSnackbar(mBinding.getRoot(), imageStateError.getErrorMessage(), null);
    }

    private void hideImageError() {
        hideSnackbar();
    }*/


    private void showImageProgressBar() {
        mBinding.imageProgressBar.setVisibility(View.VISIBLE);
    }

    private void hideImageProgressBar() {
        mBinding.imageProgressBar.setVisibility(View.GONE);
    }


    private void showImageActionButton(@StringRes int textStringRes, @NonNull Runnable action) {
        mBinding.imageActionButton.setText(textStringRes);
        mBinding.imageActionButton.setOnClickListener(v -> action.run());
        mBinding.imageActionButton.setVisibility(View.VISIBLE);
    }

    private void hideImageActionButton() {
        mBinding.imageActionButton.setText(null);
        mBinding.imageActionButton.setOnClickListener(null);
        mBinding.imageActionButton.setVisibility(View.GONE);
    }


    private void showImageMessage(@StringRes int strRes) {
        mBinding.imageMessage.setText(strRes);
        mBinding.imageMessage.setVisibility(View.VISIBLE);
    }

    private void hideImageMessage() {
        mBinding.imageMessage.setText(null);
        mBinding.imageMessage.setVisibility(View.GONE);
    }

    private void showHumorActionToast() {
        showToast(mHumorActionGenerator.getRandomMessage());
    }

    @Override
    public String getTitle() {
        return getString(R.string.FRAGMENT_VIEW_page_title);
    }
}
