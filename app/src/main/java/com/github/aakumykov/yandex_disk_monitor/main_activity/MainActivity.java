package com.github.aakumykov.yandex_disk_monitor.main_activity;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding;
import com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.ListAdapter;
import com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.list_items.ListItem;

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

        prepareLayout();
        prepareRecyclerView();
        prepareViewModel();
        subscribeToViewModel();
        subscribeToClicks();

//        if (null == savedInstanceState)
//            mViewModel.startWork("https://disk.yandex.ru/d/4OohquFasKZBE");
//        else
//            Log.d("TAG", "onCreate: ");

        if (null == savedInstanceState)
            mViewModel.startOrContinueWork();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        getMenuInflater().inflate(R.menu.refresh, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (R.id.actionRefresh == item.getItemId()) {
            mViewModel.refreshList();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void prepareLayout() {
        mViewBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());
    }

    private void prepareRecyclerView() {
        mListAdapter = new ListAdapter(this);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);

        mViewBinding.recyclerView.setAdapter(mListAdapter);
        mViewBinding.recyclerView.setLayoutManager(linearLayoutManager);

        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(this, linearLayoutManager.getOrientation());
        mViewBinding.recyclerView.addItemDecoration(dividerItemDecoration);
    }

    private void prepareViewModel() {

        YandexDiskAdapter yandexDiskAdapter = new YandexDiskAdapter();

        MainViewModelFactory factory = new MainViewModelFactory(yandexDiskAdapter);

        mViewModel = new ViewModelProvider(this, factory).get(MainViewModel.class);
    }


    private void subscribeToViewModel() {
        mViewModel.getPageState().observe(this, this::onNewPageState);
        mViewModel.getList().observe(this, this::onListChanged);
    }

    private void subscribeToClicks() {
        mCompositeDisposable.add(mListAdapter.getClicks().subscribe(this::onItemClicked));
    }



    private void onListChanged(List<ListItem> listItems) {
        mListAdapter.setList(listItems);
    }

    private void onItemClicked(ListItem listItem) {
        mViewModel.onItemClicked(listItem);
    }

}