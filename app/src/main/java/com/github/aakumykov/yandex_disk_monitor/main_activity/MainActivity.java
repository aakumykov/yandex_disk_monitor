package com.github.aakumykov.yandex_disk_monitor.main_activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding;
import com.github.aakumykov.yandex_disk_monitor.model.DiskItem;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding mViewBinding;
    private MainViewModel mViewModel;
    private final ListAdapter mListAdapter = new ListAdapter();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        mViewBinding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        mViewBinding.recyclerView.setAdapter(mListAdapter);

        MainViewModelFactory factory = new MainViewModelFactory();
        mViewModel = new ViewModelProvider(this, factory).get(MainViewModel.class);

        mViewModel.getList().observe(this, this::onListChanged);
    }

    private void onListChanged(List<DiskItem> diskItems) {
        mListAdapter.setList(diskItems);
    }
}