package com.github.aakumykov.yandex_disk_monitor.activities.main_activity2;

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

public class MainActivity2 extends BasicActivity {

    private ActivityMain2Binding mBinding;
    private FragmentManager mFragmentManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prepareLayout();
        prepareFragments(savedInstanceState);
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
