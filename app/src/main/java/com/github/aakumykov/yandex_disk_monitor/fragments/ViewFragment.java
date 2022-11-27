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
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentViewBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.other.PicassoLoadImageCallback;
import com.github.aakumykov.yandex_disk_monitor.page_state.PageState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.item_view.ItemViewViewModel;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ViewFragment extends BasicFragment {

    public static final String ITEM_ID = "ITEM_ID";
    private static final String TAG = ViewFragment.class.getSimpleName();

    private FragmentViewBinding mViewBinding;
    private Navigator mNavigator;
    private ItemViewViewModel mViewModel;


    public static ViewFragment create() {
        return new ViewFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        prepareViewModel();

        mViewBinding = FragmentViewBinding.inflate(inflater, container, false);

        mNavigator = (Navigator) requireActivity();

        return mViewBinding.getRoot();
    }

    private void prepareViewModel() {
        mViewModel = new ViewModelProvider(getViewModelStore(), App.getAppComponentStatic().getViewModelsFactory())
                .get(ItemViewViewModel.class);

        mViewModel.getPageState().observe(getViewLifecycleOwner(), this::onPageStateChanged);
        mViewModel.getImageFile().observe(getViewLifecycleOwner(), this::onImageFileChanged);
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
            String itemId = arguments.getString(ITEM_ID, null);
            mViewModel.startDisplayingItem(itemId);
        }
    }


    private void onPageStateChanged(PageState pageState) {
        final OpState mode = pageState.getMode();
        switch (mode) {
            case IDLE:
            case SUCCESS:
                hideProgress();
                hideError();
                break;
            case BUSY:
                showProgress((PageState.Busy) pageState);
                hideError();
                break;
            case ERROR:
                hideProgress();
                showError((PageState.Error) pageState);
                break;
            default:
                EnumUtils.throwUnknownValue(mode);
        }
    }

    private void showError(PageState.Error errorPageState) {
        mViewBinding.errorView.setText(errorPageState.getErrorMsg(requireContext()));
        mViewBinding.errorView.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        mViewBinding.errorView.setText("");
        mViewBinding.errorView.setVisibility(View.GONE);
    }

    private void showProgress(PageState.Busy busyPageState) {
        mViewBinding.progressBar.setVisibility(View.VISIBLE);
    }

    private void hideProgress() {
        mViewBinding.progressBar.setVisibility(View.GONE);
    }


    private void onImageFileChanged(File imageFile) {

    }



    private void displayImageFile(@Nullable String filePath, @Nullable String imageName) {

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
                .into(mViewBinding.photoView, new PicassoLoadImageCallback() {
                    @Override
                    public void onError(Exception e) {
                        showToast(ExceptionUtils.getErrorMessage(e));
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }

    private void displayImageError(@StringRes int errorMsgRes) {
        mViewBinding.photoView.setImageResource(R.drawable.ic_image_error);
        showToast(getString(errorMsgRes));
    }
}
