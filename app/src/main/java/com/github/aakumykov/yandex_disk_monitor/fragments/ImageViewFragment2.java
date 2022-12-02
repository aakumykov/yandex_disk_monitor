package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageViewBinding;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewVM2;

public class ImageViewFragment2 extends BasicFragment {

    private FragmentImageViewBinding mBinding;
    private ImageViewVM2 mViewModel;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentImageViewBinding.inflate(inflater, container, false);
        prepareAndSubscribeToViewModel();
        return mBinding.getRoot();
    }

    private void prepareAndSubscribeToViewModel() {
        mViewModel = new ViewModelProvider(requireActivity(), daggerViewModelsFactory()).get(ImageViewVM2.class);

//        mViewModel.getImageLiveData()
//        mViewModel.getSoundLiveData()
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }
}
