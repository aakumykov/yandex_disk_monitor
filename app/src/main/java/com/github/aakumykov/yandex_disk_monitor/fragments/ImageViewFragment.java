package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageViewBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.PicassoLoadImageCallback;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewVideModel;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ImageViewFragment extends BasicFragment {

    public static final String ITEM_ID = "ITEM_ID";
    public static final String IMAGE_FILE_PATH = "IMAGE_FILE_PATH";
    private static final String TAG = ImageViewFragment.class.getSimpleName();

    private FragmentImageViewBinding mViewBinding;
    private ImageViewVideModel mViewModel;
    private Navigator mNavigator;


    public static ImageViewFragment create() {
        return new ImageViewFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewModel = new ViewModelProvider(getViewModelStore(),
                App.getAppComponentStatic().getViewModelsFactory()).get(ImageViewVideModel.class);

        mViewModel.getCloudItemLiveData().observe(getViewLifecycleOwner(), this::onCloudItemChanged);

        mViewBinding = FragmentImageViewBinding.inflate(inflater, container, false);

        mNavigator = (Navigator) requireActivity();

        return mViewBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewBinding = null;
    }

    @Override
    public void onStart() {
        super.onStart();

        Bundle arguments = getArguments();
        if (null != arguments) {
            final String itemId = arguments.getString(ITEM_ID, null);
            final String filePath = arguments.getString(IMAGE_FILE_PATH, null);

            displayImageFile(filePath);

            mViewModel.startWork(itemId);
        }
    }

    private void displayImageFile(@Nullable String filePath) {

        if (null == filePath) {
            displayImageError(R.string.FRAGMENT_VIEW_no_imag_file_path);
            Log.e(TAG, "There is no image file path.");
            mNavigator.goBack();
            return;
        }

        File imageFile = new File(filePath);

        if (!imageFile.exists()) {
            displayImageError(R.string.FRAGMENT_VIEW_image_file_not_found);
            Log.e(TAG, "Image file not found at: "+filePath);
            mNavigator.goBack();
            return;
        }

        Picasso.get().load(imageFile)
                .into(mViewBinding.imageView, new PicassoLoadImageCallback() {
                    @Override
                    public void onError(Exception e) {
                        showToast(ExceptionUtils.getErrorMessage(e));
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }

    private void displayImageError(@StringRes int errorMsgRes) {
        mViewBinding.imageView.setImageResource(R.drawable.ic_image_error);
        showToast(getString(errorMsgRes));
    }


    private void onCloudItemChanged(CloudItem cloudItem) {

        if (null == cloudItem) {
            Log.e(TAG, "CloudItem is null");
            showToast(R.string.error);
            return;
        }


        displaySoundState(cloudItem.getSoundState());
    }

    private void displaySoundState(SoundState soundState) {

        int imageResource = -1;

        switch (soundState) {
            case UNKNOWN:
            case NOT_EXISTS_REMOTELY:
                break;

            case EXISTS_REMOTELY:
                imageResource = R.drawable.ic_image_view_sound_exists;
                break;

            case UPLOADING_NOW:
                imageResource = R.drawable.ic_sound_uploading_now;
                break;

            case DOWNLOADING_NOW:
                imageResource = R.drawable.ic_sound_downloading_now;
                break;

            case DOWNLOADING_ERROR:
                imageResource = R.drawable.ic_sound_downloading_error;
                break;

            case UPLOADING_ERROR:
                imageResource = R.drawable.ic_sound_uploading_error;
                break;

            default:
                EnumUtils.throwUnknownValue(soundState);
        }

        if (-1 == imageResource) {
            mViewBinding.soundView.setVisibility(View.GONE);
        }
        else {
            mViewBinding.soundView.setImageResource(imageResource);
            mViewBinding.soundView.setVisibility(View.VISIBLE);
        }
    }
}
