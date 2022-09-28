package com.github.aakumykov.yandex_disk_monitor;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;

public class StartActivity extends BasicActivity {

    private ActivityTabbedBinding mViewBinding;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallbacks;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityTabbedBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        setSupportActionBar(mViewBinding.toolbar);

        mFragmentLifecycleCallbacks = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentAttached(@NonNull FragmentManager fm, @NonNull Fragment f, @NonNull Context context) {
                super.onFragmentAttached(fm, f, context);
                updatePageTitle(f);
                updateMenu(f);
            }
        };

        getSupportFragmentManager().registerFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks, false);

        if (null == savedInstanceState)
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainerView, TabbedFragment.create(), null)
                    .commit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getSupportFragmentManager().unregisterFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks);
    }

    private void updatePageTitle(Fragment f) {
        if (f instanceof HasCustomTitle)
            setTitle(((HasCustomTitle) f).getTitle());
    }

    private void updateMenu(Fragment f) {
        if (f instanceof HasCustomActions)
            recreateMenu(((HasCustomActions) f).getCustomActions());
    }

    private void recreateMenu(CustomMenuAction[] customActions) {

        mViewBinding.toolbar.getMenu().clear();

        for (CustomMenuAction menuAction : customActions) {

        }
    }
}
