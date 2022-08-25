package com.github.aakumykov.yandex_disk_monitor.cloud_items;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.fragments.AllItemsFragment;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.interfaces.PageTitleManager;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityStartBinding;

public class CloudItemsActivity extends AppCompatActivity implements PageTitleManager {

    private ActivityStartBinding mViewBinding;
    private FragmentManager mFragmentManager;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallback;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityStartBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        mFragmentManager = getSupportFragmentManager();

        mFragmentLifecycleCallback = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentViewCreated(@NonNull FragmentManager fm, @NonNull Fragment f,
                                              @NonNull View v, @Nullable Bundle savedInstanceState) {
                super.onFragmentViewCreated(fm, f, v, savedInstanceState);
                updateUIForFragment(f);
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallback, false);

        if (null == savedInstanceState)
            mFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainerView, AllItemsFragment.create(), null)
                    .commit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mFragmentManager.unregisterFragmentLifecycleCallbacks(mFragmentLifecycleCallback);
    }


    private void updateUIForFragment(Fragment fragment) {

        if (fragment instanceof HasCustomActions)
            updateMenuActions((HasCustomActions) fragment);
    }

    private void updateMenuActions(HasCustomActions customActions) {

        Menu menu = mViewBinding.toolbar.getMenu();
        menu.clear();

        for (CustomMenuAction customMenuAction : customActions.getCustomActions()) {

            Drawable icon = ResourcesCompat.getDrawable(getResources(), customMenuAction.iconRes, getTheme());
            if (null != icon)
                icon.setTint(Color.WHITE);

            MenuItem menuItem = menu.add(customMenuAction.titleRes);
            menuItem.setIcon(icon);
            menuItem.setOnMenuItemClickListener(item -> {
                customMenuAction.actionRunnable.run();
                return true;
            });
            menuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        }
    }

    @Override
    public void setPageTitle(String title) {
        mViewBinding.toolbar.setTitle(title);
    }
}
