package com.github.aakumykov.yandex_disk_monitor.activities;

import android.os.Bundle;
import android.view.Menu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityStartBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.TabbedFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.ViewFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.MenuHelper;
import com.github.aakumykov.yandex_disk_monitor.view_model.interaction.InteractionViewModel;

public class StartActivity extends BasicActivity implements Navigator {

    private ActivityStartBinding mViewBinding;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallbacks;
    @Nullable private Fragment mCurrentFragment;
    private FragmentManager mFragmentManager;
    private InteractionViewModel mInteractionViewModel;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityStartBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());
        setSupportActionBar(mViewBinding.toolbar);

        mInteractionViewModel = new ViewModelProvider(this).get(InteractionViewModel.class);
        mInteractionViewModel.getClicks().observe(this, this::onItemClicked);

        mFragmentManager = getSupportFragmentManager();

        mFragmentLifecycleCallbacks = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);
                mCurrentFragment = f;
                updatePageTitle(f);
                updateMenu();
                updateHomeButton();
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks, false);

        if (null == savedInstanceState)
            mFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainerView, TabbedFragment.create(), null)
                    .commit();
    }

    private void onItemClicked(@NonNull CloudItem cloudItem) {
            displayImage(cloudItem);
    }

    private void displayImage(CloudItem cloudItem) {

        Bundle arguments = new Bundle();
        arguments.putString(ViewFragment.IMAGE_FILE_PATH, cloudItem.getImageFilePath());
        arguments.putString(ViewFragment.IMAGE_NAME, cloudItem.name);

        ViewFragment fragment = ViewFragment.create();
        fragment.setArguments(arguments);

        loadFragment(fragment);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mFragmentManager.unregisterFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        updateMenu();
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
//        return super.onSupportNavigateUp();
        mFragmentManager.popBackStack();
        return true;
    }

    private void updatePageTitle(Fragment f) {
        if (f instanceof HasCustomTitle)
            setTitle(((HasCustomTitle) f).getTitle());
    }

    private void updateMenu() {

        final Menu menu = mViewBinding.toolbar.getMenu();
        menu.clear();

        if (mCurrentFragment instanceof HasCustomActions) {

            final CustomMenuAction[] customActions = ((HasCustomActions) mCurrentFragment).getCustomActions();

            for (CustomMenuAction menuAction : customActions)
                MenuHelper.addMenuItem(this, menu, menuAction);
        }
    }

    private void updateHomeButton() {
        final ActionBar actionBar = getSupportActionBar();

        if (null == actionBar)
            return;

        if (mFragmentManager.getBackStackEntryCount() > 0)
            actionBar.setDisplayHomeAsUpEnabled(true);
        else
            actionBar.setDisplayHomeAsUpEnabled(false);
    }


    @Override
    public void goBack() {
        mFragmentManager.popBackStack();
    }

    @Override
    public void goToPreferences() {
        mFragmentManager.beginTransaction()
                .addToBackStack(null)
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, SettingsFragment.create(), null)
                .commit();
    }

    @Override
    public void goToNewItems() {
        showToast(R.string.not_implemented_yet);
    }


    /**
     * Отображает фрагмент, добавляя его в стопку.
     * @param fragment
     */
    private void loadFragment(@NonNull Fragment fragment) {
        mFragmentManager.beginTransaction()
                .addToBackStack(null)
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, fragment)
                .commit();
    }

}
