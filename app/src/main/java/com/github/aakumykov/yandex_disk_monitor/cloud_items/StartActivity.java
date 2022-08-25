package com.github.aakumykov.yandex_disk_monitor.cloud_items;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.all_items_fragment.AllItemsFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityStartBinding;

public class StartActivity extends AppCompatActivity {

    private ActivityStartBinding mBinding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mBinding = ActivityStartBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        if (null == savedInstanceState)
            getSupportFragmentManager().beginTransaction()
                    .addToBackStack(null) // ?
                    .setReorderingAllowed(true) // ?
                    .add(R.id.fragmentContainerView, AllItemsFragment.class, null)
                    .commit();
    }
}
