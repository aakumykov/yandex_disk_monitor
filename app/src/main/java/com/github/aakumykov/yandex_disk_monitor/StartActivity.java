package com.github.aakumykov.yandex_disk_monitor;

import android.content.Context;
import android.os.Bundle;
import android.view.Menu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.MenuHelper;

public class StartActivity extends BasicActivity implements Navigator {

    private ActivityTabbedBinding mViewBinding;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallbacks;
    @Nullable private Fragment mCurrentFragment;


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
                mCurrentFragment = f;
                updatePageTitle(f);
                updateMenu();
                updateHomeButton();
            }
        };

        getSupportFragmentManager().registerFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks, false);

        if (null == savedInstanceState)
            getSupportFragmentManager().beginTransaction()
                    .addToBackStack(null)
                    .replace(R.id.fragmentContainerView, TabbedFragment.create(), null)
                    .commit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getSupportFragmentManager().unregisterFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        updateMenu();
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
//        return super.onSupportNavigateUp();
        getSupportFragmentManager().popBackStack();
        return true;
    }

    private void updatePageTitle(Fragment f) {
        if (f instanceof HasCustomTitle)
            setTitle(((HasCustomTitle) f).getTitle());
    }

    private void updateMenu() {
        if (mCurrentFragment instanceof HasCustomActions) {

            final CustomMenuAction[] customActions = ((HasCustomActions) mCurrentFragment).getCustomActions();
            final Menu menu = mViewBinding.toolbar.getMenu();

            menu.clear();

            for (CustomMenuAction menuAction : customActions)
                MenuHelper.addMenuItem(this, menu, menuAction);
        }
    }

    private void updateHomeButton() {
        final ActionBar actionBar = getSupportActionBar();

        if (null == actionBar)
            return;

        if (getSupportFragmentManager().getBackStackEntryCount() > 1)
            actionBar.setDisplayHomeAsUpEnabled(true);
        else
            actionBar.setDisplayHomeAsUpEnabled(false);
    }


    @Override
    public void goBack() {
        getSupportFragmentManager().popBackStack();
    }

    @Override
    public void goToPreferences() {
        getSupportFragmentManager().beginTransaction()
                .addToBackStack(null)
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, SettingsFragment.create(), null)
                .commit();
    }

    @Override
    public void goToNewItems() {
        showToast(R.string.not_implemented_yet);
    }
}
