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
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ImageDisplayer;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.PageTitleManager;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.IconUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;


public class TabbedActivity extends BasicActivity
        implements PageTitleManager, ImageDisplayer, Navigator
{
    private static final String TAG = TabbedActivity.class.getSimpleName();
    private ActivityTabbedBinding mViewBinding;
    private Fragment mCurrentFragment;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityTabbedBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        setSupportActionBar(mViewBinding.toolbar);

        MyPagerAdapter pagerAdapter = new MyPagerAdapter(this);
        mViewBinding.viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(
                mViewBinding.tabLayout,
                mViewBinding.viewPager,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override
                    public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                        tab.setText(getString(
                                (0 == position) ?
                                    R.string.TAB_all_items :
                                    R.string.TAB_new_items
                        ));
                    }
                }
        ).attach();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        updateMenu();
        return true;
    }

    @Override
    public void setPageTitle(String title) {
        setTitle(title);
    }

    @Override
    public void goToDisplayImage(CloudItem cloudItem) {

        /*Bundle arguments = new Bundle();
        arguments.putString(ViewFragment.IMAGE_FILE_PATH, cloudItem.getImageFilePath());
        arguments.putString(ViewFragment.IMAGE_NAME, cloudItem.name);

        ViewFragment fragment = ViewFragment.create();
        fragment.setArguments(arguments);

        loadFragment(fragment);*/
    }


    private void updateMenu() {

        Menu menu = mViewBinding.toolbar.getMenu();
        menu.clear();

        if (mCurrentFragment instanceof HasCustomActions)
            updateMenuActions((HasCustomActions) mCurrentFragment);

        addDefaultMenuItems(menu);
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

    private void addDefaultMenuItems(Menu menu) {

        getMenuInflater().inflate(R.menu.default_menu, menu);

        MenuItem menuItem1 = menu.findItem(R.id.actionAppProperties).setOnMenuItemClickListener(item -> {
            openAndroidAppProperties();
            return true;
        });
        IconUtils.colorizeMenuIcon(menuItem1, Color.WHITE);


        MenuItem menuItem2 = menu.findItem(R.id.actionSettings).setOnMenuItemClickListener(item -> {
            goToPreferences();
            return true;
        });
        IconUtils.colorizeMenuIcon(menuItem2, Color.WHITE);


        final int menuId = View.generateViewId();
        menu.add(Menu.NONE, menuId, Menu.NONE, R.string.MENU_ITEM_new_items);
        final MenuItem newItemsMenuItem = menu.findItem(menuId);
        newItemsMenuItem.setIcon(R.drawable.ic_new_items);
        newItemsMenuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        newItemsMenuItem.setOnMenuItemClickListener(item -> {
            goToNewItems();
            return true;
        });
        IconUtils.colorizeMenuIcon(newItemsMenuItem, Color.WHITE);
    }


    private void openAndroidAppProperties() {
        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    @Override
    public void goBack() {

    }

    @Override
    public void goToPreferences() {

    }

    @Override
    public void goToNewItems() {
//        mViewBinding.tabLayout.selectTab(,);
        mViewBinding.viewPager.setCurrentItem(1);
    }

}
