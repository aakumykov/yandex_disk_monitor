package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.ImageDisplayController;
import com.github.aakumykov.yandex_disk_monitor.ItemAction;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageView2Binding;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.BundleHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;

import org.greenrobot.eventbus.Subscribe;

import java.util.List;

public class ImageViewFragment2 extends Fragment {

    public static final String CLOUD_ITEM_ID = "CLOUD_ITEM_ID";

    private FragmentImageView2Binding mBinding;
    private ImageDisplayController mImageDisplayController;
    private ImageViewViewModel mImageViewViewModel;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentImageView2Binding.inflate(inflater, container, false);

        prepareViewControllers();
        prepareViewModel();
        subscribeToFullList();
        startToWork();

        return mBinding.getRoot();
    }

    private void prepareViewControllers() {
        mImageDisplayController = new ImageDisplayController(mBinding.recyclweView);
    }

    private void prepareViewModel() {
        mImageViewViewModel = DaggerViewModelsHelper.get(this, ImageViewViewModel.class);
    }

    private void subscribeToFullList() {
        mImageViewViewModel.getItemsList().observe(getViewLifecycleOwner(),
                cloudItemList -> mImageDisplayController.setList(cloudItemList));
    }

    private void startToWork() {
        final Bundle arguments = getArguments();
        if (null == arguments) {
            // TODO: showError
            return;
        }

        final String itemId = arguments.getString(CLOUD_ITEM_ID, null);
        if (null == itemId) {
            // TODO: showError
            return;
        }

        final CloudItem cloudItem = mImageViewViewModel.getItem(itemId);
        mImageDisplayController.showItem(cloudItem);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mImageDisplayController.release();
        mBinding = null;
    }

    public static ImageViewFragment2 create(@NonNull String itemId) {
        ImageViewFragment2 fragment = new ImageViewFragment2();
        fragment.setArguments(BundleHelper.create(CLOUD_ITEM_ID, itemId));
        return fragment;
    }
}
