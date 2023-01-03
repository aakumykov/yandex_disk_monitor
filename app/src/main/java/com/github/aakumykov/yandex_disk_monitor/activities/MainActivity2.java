package com.github.aakumykov.yandex_disk_monitor.activities;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMain2Binding;
import com.github.aakumykov.yandex_disk_monitor.fragments.ListFragment2;
import com.github.aakumykov.yandex_disk_monitor.fragments.PreparationFragment;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.InteractionViewModel;

public class MainActivity2 extends BasicActivity {

    private ActivityMain2Binding mBinding;
    private FragmentManager mFragmentManager;
    private InteractionViewModel mInteractionViewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prepareViewModel();
        prepareLayout();
        prepareFragments(savedInstanceState);
    }

    private void prepareViewModel() {
        mInteractionViewModel = DaggerViewModelsHelper.get(this, InteractionViewModel.class);
        mInteractionViewModel.getItemClickEvents().observe(this, this::onItemClicked);
    }

    private void onItemClicked(CloudItem cloudItem) {
        showToast(cloudItem.name);
    }

    private void prepareLayout() {
        mBinding = ActivityMain2Binding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());
    }

    private void prepareFragments(@Nullable Bundle savedInstanceState) {
        mFragmentManager = getSupportFragmentManager();

        if (null == savedInstanceState) {
            if (!App.preferences().getPreparationIsDone())
                setFragment(PreparationFragment.create());
            else
                setFragment(ListFragment2.create());
        }
    }

    /**
     * Отображает фрагмент, очищая стопку фрагментов.
     * @param fragment
     */
    private void setFragment(@NonNull Fragment fragment) {

        mFragmentManager.clearBackStack(null);

        mFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainerView, fragment, null)
                .commit();
    }
}
