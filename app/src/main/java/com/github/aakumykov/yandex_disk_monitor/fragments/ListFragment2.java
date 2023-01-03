package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter2;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.InteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.list_view_model.ListViewModel;

import java.util.List;

public class ListFragment2 extends BasicFragment implements HasCustomTitle {

    private FragmentList2Binding mBinding;
    private ListAdapter2 mListAdapter;
    private ListStateProcessor mListStateProcessor;

    public static ListFragment2 create() {
        return new ListFragment2();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentList2Binding.inflate(inflater, container, false);
        prepareView();
        prepareRecyclerView();
        prepareViewModel();
        return mBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }

    @Override
    public String getTitle() {
        return getString(R.string.ALL_ITEMS_FRAGMENT_page_title);
    }


    private void prepareView() {
        mListStateProcessor = new ListStateProcessor(mBinding);
    }

    private void prepareRecyclerView() {
        final InteractionViewModel interactionViewModel = new ViewModelProvider(getViewModelStore(), daggerViewModelsFactory())
                .get(InteractionViewModel.class);

        mListAdapter = new ListAdapter2(interactionViewModel);

        mBinding.recyclerView.setAdapter(mListAdapter);
        mBinding.recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        mBinding.recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.HORIZONTAL));
        mBinding.recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
    }

    private void prepareViewModel() {
        ListViewModel listViewModel = new ViewModelProvider(getViewModelStore(), daggerViewModelsFactory()).get(ListViewModel.class);
        listViewModel.getListStateLiveData().observe(getViewLifecycleOwner(), listState -> mListStateProcessor.onListStateChanged(listState));
        listViewModel.getAllItemsLiveData().observe(getViewLifecycleOwner(), this::onListChanged);
    }


    private void onListChanged(List<CloudItem> cloudItemList) {
        mListAdapter.setList(cloudItemList);
    }

}
