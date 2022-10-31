package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.dagger2.AppComponent;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentPreparationBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.view_model.preparation.PreparationViewModel;

public class PreparationFragment extends Fragment implements HasCustomTitle {

    private PreparationViewModel mViewModel;
    private FragmentPreparationBinding mBinding;

    public static PreparationFragment create() {
        return new PreparationFragment();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        prepareViewModel();

        mBinding = FragmentPreparationBinding.inflate(getLayoutInflater(), container, false);
        return mBinding.getRoot();
    }

    private void prepareViewModel() {

        final AppComponent appComponent = getAppComponent();


//        final PreparationViewModelFactory factory = new PreparationViewModelFactory(
//
//        )
//
//        mViewModel = new ViewModelProvider(requireActivity(), factory).get(PreparationViewModel.class);
    }

    private AppComponent getAppComponent() {
        return ((App) requireActivity().getApplication()).getAppComponent();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }


    @Override
    public String getTitle() {
        return getString(R.string.PREPARATION_FRAGMENT_page_title);
    }
}
