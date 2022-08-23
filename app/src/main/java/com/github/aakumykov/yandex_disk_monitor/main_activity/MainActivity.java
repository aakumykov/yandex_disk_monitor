package com.github.aakumykov.yandex_disk_monitor.main_activity;

import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListItem;

import java.util.List;

import io.reactivex.disposables.CompositeDisposable;

public class MainActivity extends BasicActivity {

    private ActivityMainBinding mViewBinding;
    private MainViewModel mViewModel;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private ListAdapter mListAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        mListAdapter = new ListAdapter();
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);

        mViewBinding.recyclerView.setAdapter(mListAdapter);
        mViewBinding.recyclerView.setLayoutManager(linearLayoutManager);

        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(this, linearLayoutManager.getOrientation());
        mViewBinding.recyclerView.addItemDecoration(dividerItemDecoration);

        mViewModel = new ViewModelProvider(this).get(MainViewModel.class);
        mViewModel.getPageState().observe(this, this::onNewPageState);
        mViewModel.getList().observe(this, this::onListChanged);

        mCompositeDisposable.add(mListAdapter.getClicks().subscribe(this::onItemClicked));

        if (null == savedInstanceState)
            mViewModel.startWork();
    }

    private void onItemClicked(ListItem listItem) {
        Toast.makeText(this, listItem.getTitle(), Toast.LENGTH_SHORT).show();
    }

    private void onListChanged(List<ListItem> listItems) {
        mListAdapter.setList(listItems);
    }

}