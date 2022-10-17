package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentListBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ItemClickListener;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.other.ScreenPreferences;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.CloudItemAdapter;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenUtils;
import com.github.aakumykov.yandex_disk_monitor.view_model.interaction.InteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.ListViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.ListViewModelFactory;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.ListViewModelFactoryHelper;

import java.util.List;

public abstract class ListFragment extends BasicFragment implements
        HasCustomActions, ItemClickListener, HasCustomTitle {

    private FragmentListBinding mViewBinding;
    private ListViewModel mViewModel;
    private CloudItemAdapter mAdapter; // TODO: ListAdapter
    private InteractionViewModel mInteractionViewModel;
    private ScreenPreferences mScreenPreferences;


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewBinding = FragmentListBinding.inflate(inflater, container, false);

        final ListViewModelFactory factory = ListViewModelFactoryHelper.create(requireContext());

        mViewModel = new ViewModelProvider(requireActivity(), factory).get(ListViewModel.class);
        mInteractionViewModel = new ViewModelProvider(requireActivity()).get(InteractionViewModel.class);

        mAdapter = new CloudItemAdapter(requireContext(), this);
        mViewBinding.recyclerView.setAdapter(mAdapter);

        mScreenPreferences = new ScreenPreferences(
                requireContext().getResources(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()));

        final int colsCount = ScreenUtils.isPortraitMode(requireContext()) ?
                mScreenPreferences.portraitColsCount() : mScreenPreferences.landscapeColsCount();

        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(requireContext(), colsCount);
        mViewBinding.recyclerView.setLayoutManager(layoutManager);

        DividerItemDecoration hItemDecoration = new DividerItemDecoration(requireContext(),
                DividerItemDecoration.HORIZONTAL);

        DividerItemDecoration vItemDecoration = new DividerItemDecoration(requireContext(),
                DividerItemDecoration.VERTICAL);

        mViewBinding.recyclerView.addItemDecoration(hItemDecoration);
        mViewBinding.recyclerView.addItemDecoration(vItemDecoration);

        mViewModel.getToastLiveData().observe(getViewLifecycleOwner(), this::onNewToast);
        mViewModel.getListStateLiveData().observe(getViewLifecycleOwner(), this::onListStateChanged);

        mViewBinding.swipeRefreshLayout.setOnRefreshListener(this::onRefreshRequested);

        return mViewBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewBinding = null;
    }

    @Override
    public void onStart() {
        super.onStart();
        // FIXME: кажется, из-за этого артефакты при разблокировке экрана
        getListLiveData().observe(this, this::onListChanged);
    }


    // Методы, использующиеся в классах-потомках
    protected abstract LiveData<List<CloudItem>> getListLiveData();

    protected ListViewModel viewModel() {
        return mViewModel;
    }


    // Методы обработки подписок
    protected void onListChanged(List<CloudItem> cloudItemList) {
        mAdapter.setList(cloudItemList);
    }

    private void onListStateChanged(ListState listState) {
        switch (listState.mode) {
            case IDLE:
                setIdleListState();
                break;
            case PROGRESS:
                setProgressListState((BusyListState) listState);
                break;
            case ERROR:
                setErrorListState((ErrorListState) listState);
                break;
            default:
                EnumUtils.throwUnknownValue(listState.mode);
        }
    }

    private void onNewToast(TextMessage textMessage) {
        showToast(textMessage.getText(requireContext()));
    }


    // Методы изменения интерфейса
    private void setIdleListState() {
        hideRefreshing();
    }

    private void setProgressListState(BusyListState progressPageState) {
        showRefreshing();
    }

    private void setErrorListState(ErrorListState errorPageState) {
        hideRefreshing();
    }


    private void showRefreshing() {
        mViewBinding.swipeRefreshLayout.setRefreshing(true);
    }

    private void hideRefreshing() {
        mViewBinding.swipeRefreshLayout.setRefreshing(false);
    }


    // Реализация интерфейса HasCustomActions
    @Override
    public CustomMenuAction[] getCustomActions() {

        return new CustomMenuAction[] {
                /*new CustomMenuAction(
                        R.drawable.ic_load_list,
                        R.string.MENU_ITEM_load_list,
                        true,
                        () -> mViewModel.loadInitialList()
                )
                , new CustomMenuAction(
                        R.drawable.ic_refresh,
                        R.string.MENU_ITEM_refresh,
                        true,
                        () -> mViewModel.refreshList()
                )
                , new CustomMenuAction(
                        R.drawable.ic_delete,
                        R.string.MENU_ITEM_clear_db,
                        false,
                        () -> mViewModel.clearDB()
                )*/
        };
    }


    // Реализация интерфейса ItemClickListener
    @Override
    public void onItemClicked(CloudItem cloudItem) {
        if (cloudItem.hasImage())
            mInteractionViewModel.sendItemClick(cloudItem);
        else
            showToast(R.string.LIST_FRAGMENT_image_not_loaded_yet);
    }

    @Override
    public void onItemStateClicked(CloudItem cloudItem) {

        /*if (cloudItem.hasError()) {

            String errorMessage = cloudItem.errorMessage;

            if (null == errorMessage)
                errorMessage = string(R.string.CLOUD_ITEM_unknown_error);

            Snackbar.make(mViewBinding.getRoot(), errorMessage, BaseTransientBottomBar.LENGTH_LONG)
                    .show();
        }*/
    }


    // Другие методы
    private void onRefreshRequested() {
        mViewModel.refreshList();
    }
}
