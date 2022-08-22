package com.github.aakumykov.yandex_disk_monitor.main_activity;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding;
import com.github.aakumykov.yandex_disk_monitor.page_view_state.ErrorPageState;
import com.github.aakumykov.yandex_disk_monitor.page_view_state.PageState;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter;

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

        mViewModel.getPageState().observe(this, this::onNewPageState);

        mViewBinding.startButton.setOnClickListener(v -> {
            mViewModel.startWork();
        });
    }


    private void showIdlePageState() {
        hideProgressBar();
        hideError();
    }

    private void showProgressPageState() {
        showProgressBar();
        hideError();
    }

    private void showErrorPageState(ErrorPageState errorPageState) {
        hideProgressBar();
        showError(errorPageState.getMessage());
    }


    private void showProgressBar() {
        mViewBinding.progressBar.setVisibility(View.VISIBLE);
    }

    private void hideProgressBar() {
        mViewBinding.progressBar.setVisibility(View.GONE);
    }

    private void showError(String errorMsg) {
        mViewBinding.errorView.setText(errorMsg);
        mViewBinding.errorView.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        mViewBinding.errorView.setVisibility(View.GONE);
    }


    private void onNewPageState(PageState pageState) {
        switch (pageState.mode) {
            case IDLE:
                showIdlePageState();
                break;
            case PROGRESS:
                showProgressPageState();
                break;
            case ERROR:
                showErrorPageState((ErrorPageState) pageState);
                break;
            default:
                throw new IllegalArgumentException("Неизвестное значение: "+pageState.mode);
        }
    }
}