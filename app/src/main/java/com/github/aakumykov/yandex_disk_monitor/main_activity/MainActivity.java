package com.github.aakumykov.yandex_disk_monitor.main_activity;

import android.os.Bundle;

import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter;

public class MainActivity extends BasicActivity {

    private ActivityMainBinding mViewBinding;
    private MainViewModel mViewModel;
    private final ListAdapter mListAdapter = new ListAdapter();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        mViewModel = new ViewModelProvider(this).get(MainViewModel.class);

        mViewModel.getPageState().observe(this, this::onNewPageState);

        mViewBinding.startButton.setOnClickListener(v -> {
            mViewModel.startWork();
        });
    }

}