package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageViewBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.PicassoLoadImageCallback;
import com.github.aakumykov.yandex_disk_monitor.other.SoundStateHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.squareup.picasso.Picasso;

public class ImageViewFragment extends BasicFragment {

    public static final String ITEM_ID = "ITEM_ID";
    public static final String IMAGE_FILE_PATH = "IMAGE_FILE_PATH";
    public static final String IMAGE_URL = "IMAGE_URL";
    private static final String TAG = ImageViewFragment.class.getSimpleName();

    private FragmentImageViewBinding mViewBinding;
    private ImageViewViewModel mViewModel;
    private Navigator mNavigator;
    private String mImageURL;


    public static ImageViewFragment create() {
        return new ImageViewFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewModel = new ViewModelProvider(getViewModelStore(),
                App.getAppComponentStatic().getViewModelsFactory()).get(ImageViewViewModel.class);

        mViewModel.getCloudItemLiveData().observe(getViewLifecycleOwner(), this::onCloudItemChanged);

        mViewBinding = FragmentImageViewBinding.inflate(inflater, container, false);

        mNavigator = (Navigator) requireActivity();

        return mViewBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Picasso.get().cancelRequest(mViewBinding.imageView);
        mViewBinding = null;
    }

    @Override
    public void onStart() {
        super.onStart();

        Bundle arguments = getArguments();
        if (null != arguments) {
            final String itemId = arguments.getString(ITEM_ID, null);
            final String imageURL = arguments.getString(IMAGE_URL);

            displayImage(imageURL);

            mViewModel.startWork(itemId);
        }
    }


    private void displayImage(@Nullable String imageURL) {

        if (null == imageURL) {
            showToast(R.string.FRAGMENT_VIEW_no_image_url);
            Log.e(TAG, "There is no image url.");
            mNavigator.goBack();
            return;
        }

        mImageURL = imageURL;

        loadAndShowImage();
    }

    private void loadAndShowImage() {

        mViewBinding.progressBar.setVisibility(View.VISIBLE);

        Picasso.get().load(mImageURL)
                .error(R.drawable.ic_image_error)
                .into(mViewBinding.imageView, new PicassoLoadImageCallback() {
                    @Override
                    public void onSuccess() {
                        super.onSuccess();
                        mViewBinding.progressBar.setVisibility(View.GONE);
                        mViewBinding.imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                        mViewBinding.imageView.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onError(Exception e) {
                        mViewBinding.progressBar.setVisibility(View.GONE);
                        mViewBinding.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        mViewBinding.imageView.setVisibility(View.VISIBLE);

                        showError(ExceptionUtils.getErrorMessage(e));
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }


    private void onCloudItemChanged(CloudItem cloudItem) {

        if (null == cloudItem) {
            Log.e(TAG, "CloudItem is null");
            showToast(R.string.error);
            return;
        }

        SoundStateHelper.displaySoundState(cloudItem.getSoundState(), mViewBinding.soundView);
    }

    private void showError(String errorMessage) {
        Snackbar.make(mViewBinding.getRoot(), errorMessage, BaseTransientBottomBar.LENGTH_INDEFINITE)
                .setTextColor(getResources().getColor(R.color.image_view_error_snackbar_text))
                .setAction(R.string.one_more_time, v -> loadAndShowImage())
                .show();
    }
}
