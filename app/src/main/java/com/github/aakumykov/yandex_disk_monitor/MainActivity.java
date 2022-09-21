package com.github.aakumykov.yandex_disk_monitor;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.ListFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.ViewFragment;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ImageDisplayer;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.PageTitleManager;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;

public class MainActivity extends AppCompatActivity
        implements PageTitleManager, ImageDisplayer, Navigator
{
    private ActivityMainBinding mViewBinding;
    private FragmentManager mFragmentManager;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallback;
    private Fragment mCurrentFragment;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        setSupportActionBar(mViewBinding.toolbar);

        mFragmentManager = getSupportFragmentManager();

        mFragmentLifecycleCallback = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentViewCreated(@NonNull FragmentManager fm, @NonNull Fragment f,
                                              @NonNull View v, @Nullable Bundle savedInstanceState) {
                super.onFragmentViewCreated(fm, f, v, savedInstanceState);

                mCurrentFragment = f;

                updateMenu();
                updateBackButton();
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallback, false);

        if (null == savedInstanceState)
            mFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainerView, ListFragment.create(), null)
                    .commit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mFragmentManager.unregisterFragmentLifecycleCallbacks(mFragmentLifecycleCallback);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        updateMenu();
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }


    private void updateMenu() {

        clearMenu();

        if (mCurrentFragment instanceof HasCustomActions)
            updateMenuActions((HasCustomActions) mCurrentFragment);

        addDefaultMenu();
    }

    private void clearMenu() {
        Menu menu = mViewBinding.toolbar.getMenu();
        menu.clear();
    }

    private void updateBackButton() {

        boolean upButtonEnabled = mFragmentManager.getBackStackEntryCount() > 0;

        ActionBar actionBar = getSupportActionBar();

        if (null != actionBar) {
            actionBar.setDisplayHomeAsUpEnabled(upButtonEnabled);
            actionBar.setDisplayShowHomeEnabled(upButtonEnabled);
        }
    }

    private void updateMenuActions(HasCustomActions customActions) {

        Menu menu = mViewBinding.toolbar.getMenu();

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

    private void addDefaultMenu() {

        Menu menu = mViewBinding.toolbar.getMenu();
        getMenuInflater().inflate(R.menu.default_menu, menu);


        MenuItem menuItem1 = menu.findItem(R.id.actionAppProperties).setOnMenuItemClickListener(item -> {
            openAppProperties();
            return true;
        });
        colorizeMenuIcon(menuItem1);


        MenuItem menuItem2 = menu.findItem(R.id.actionSettings).setOnMenuItemClickListener(item -> {
            openSettings();
            return true;
        });
        colorizeMenuIcon(menuItem2);
    }

    private void colorizeMenuIcon(MenuItem menuItem) {
        Drawable icon = menuItem.getIcon();
        icon.setTint(Color.WHITE);
        menuItem.setIcon(icon);
    }


    @Override
    public void setPageTitle(String title) {
        mViewBinding.toolbar.setTitle(title);
    }

    @Override
    public void displayImage(CloudItem cloudItem) {

        Bundle arguments = new Bundle();
        arguments.putString(ViewFragment.IMAGE_FILE_PATH, cloudItem.getImageFilePath());
        arguments.putString(ViewFragment.IMAGE_NAME, cloudItem.name);

        ViewFragment fragment = ViewFragment.create();
        fragment.setArguments(arguments);

        mFragmentManager.beginTransaction()
                .addToBackStack(null)
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, fragment)
                .commit();
    }

    @Override
    public void goBack() {
        mFragmentManager.popBackStack();
    }

    @Override
    public void openSettings() {
        mFragmentManager.beginTransaction()
                .addToBackStack(null)
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, SettingsFragment.create())
                .commit();
    }

    private void openAppProperties() {
        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }
}
