package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentViewBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.PageTitleManager;
import com.github.aakumykov.yandex_disk_monitor.other.PicassoLoadImageCallback;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ViewFragment extends Fragment {

    public static final String IMAGE_FILE_PATH = "IMAGE_FILE_PATH";
    public static final String IMAGE_NAME = "IMAGE_FILE_NAME";
    private static final String TAG = ViewFragment.class.getSimpleName();

    private FragmentViewBinding mViewBinding;
    private PageTitleManager mPageTitleManager;
    private Navigator mNavigator;


    public static ViewFragment create() {
        return new ViewFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewBinding = FragmentViewBinding.inflate(inflater, container, false);

        mPageTitleManager = (PageTitleManager) requireActivity();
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
            String filePath = arguments.getString(IMAGE_FILE_PATH, null);
            String imageName = arguments.getString(IMAGE_NAME, null);
            displayImageFile(filePath, imageName);
        }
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

        /*Drawable imagePlaceholder = ResourcesCompat.getDrawable(
                requireContext().getResources(),
                R.drawable.ic_image_placeholder,
                requireActivity().getTheme()
        );*/

        mPageTitleManager.setPageTitle(imageName);

        Picasso.get().load(imageFile)
                .into(mViewBinding.imageView, new PicassoLoadImageCallback() {
                    @Override
                    public void onError(Exception e) {
                        toast(ExceptionUtils.getErrorMessage(e));
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }

    private void displayImageError(@StringRes int errorMsgRes) {
        mViewBinding.imageView.setImageResource(R.drawable.ic_image_error);
        toast(getString(errorMsgRes));
    }

    private void toast(String errorMessage) {
        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
    }
}
