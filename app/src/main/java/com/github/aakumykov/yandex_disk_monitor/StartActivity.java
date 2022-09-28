package com.github.aakumykov.yandex_disk_monitor;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityTabbedBinding;

public class StartActivity extends BasicActivity {

    private ActivityTabbedBinding mViewBinding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityTabbedBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        if (null == savedInstanceState)
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainerView, TabbedFragment.create(), null)
                    .commit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
