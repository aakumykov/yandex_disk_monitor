package com.github.aakumykov.yandex_disk_monitor.cloud_items.all_items_fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.cloud_item_reciclerview.CloudItemAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentWithListBinding;

import java.util.List;

public class AllItemsFragment extends Fragment {

    private FragmentWithListBinding mViewBinding;
    private FragmentViewModel mViewModel;
    private CloudItemAdapter mAdapter;
    private RecyclerView.LayoutManager mLayoutManager;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewBinding = FragmentWithListBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(requireActivity()).get(FragmentViewModel.class);

        mAdapter = new CloudItemAdapter(requireContext());
        mLayoutManager = new GridLayoutManager(requireContext(), 2);
//        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(requireContext(), DividerItemDecoration.HORIZONTAL);

        mViewBinding.recyclerView.setAdapter(mAdapter);
        mViewBinding.recyclerView.setLayoutManager(mLayoutManager);
//        mViewBinding.recyclerView.addItemDecoration(dividerItemDecoration);

        return mViewBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewBinding = null;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onStart() {
        super.onStart();
        mViewModel.getList().observe(this, this::onListChanged);
    }

    private void onListChanged(List<CloudItem> cloudItemList) {
        mAdapter.setList(cloudItemList);
    }
}
