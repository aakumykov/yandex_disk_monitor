package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageView2Binding;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCommand;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.PagerController;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.PagerControllerAdapter;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.item_view_type_detector.ItemViewTypeDetectorFactory;
import com.github.aakumykov.yandex_disk_monitor.utils.BundleHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.PreScrolledList;

public class ImageViewFragment extends BasicFragment implements
        PagerController.PageChangeListener, ViewHolderCallback
{
    public static final String ITEM_ID = "ITEM_ID";
    private FragmentImageView2Binding mBinding;
    private PagerController mPagerController;
    private ImageViewViewModel mViewModel;


    public static ImageViewFragment create(String itemId) {
        ImageViewFragment fragment = new ImageViewFragment();
        fragment.setArguments(BundleHelper.create(ITEM_ID, itemId));
        return fragment;
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mBinding = FragmentImageView2Binding.inflate(inflater, container, false);

        prepareViewModel();
        preparePagerController();
        startWork();

        return mBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        releasePagerController();
        mBinding = null;
    }


    @Override
    public void onPagerItemChanged(CloudItem cloudItem) {
        mViewModel.changeActiveItem(cloudItem);
    }

    @Override
    public void onViewHolderCommand(ViewHolderCommand command) {
        switch (command) {
            case RELOAD:
                mViewModel.reloadItem();
                break;
            default:
                EnumUtils.throwUnknownValue(command);
        }
    }



    private void prepareViewModel() {
        mViewModel = DaggerViewModelsHelper.get(this, ImageViewViewModel.class);
    }

    private void preparePagerController() {
        PagerRecyclerView<CloudItem> pagerRecyclerView = mBinding.recyclerView;

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);

        ItemViewHolderFactory itemViewHolderFactory = new ItemViewHolderFactory(requireContext(), this);
        ItemViewTypeDetectorFactory viewTypeDetectorFactory = App.getAppComponentStatic().getItemViewTypeDetectorFactory();

        PagerControllerAdapter pagerControllerAdapter = new PagerControllerAdapter(diffUtilCallback(), viewTypeDetectorFactory, itemViewHolderFactory);

        mPagerController = new PagerController(pagerRecyclerView, linearLayoutManager, pagerControllerAdapter);
        mPagerController.setPageChangeListener(this);
    }

    private void releasePagerController() {
        mPagerController.unsetPageChangeListener();
    }

    private void startWork() {

        Bundle arguments = getArguments();
        if (null == arguments) {
            showToast(R.string.ERROR_no_arguments);
            return;
        }

        final String itemId = arguments.getString(ITEM_ID, null);
        if (null == itemId) {
            showToast(R.string.ERROR_no_item_id);
            return;
        }

        mViewModel.setScrollOffsetItemId(itemId);
        mViewModel.getPreScrolledList().observe(getViewLifecycleOwner(), this::onPreScrolledListChanged);
    }

    private void onPreScrolledListChanged(PreScrolledList preScrolledList) {
        if (preScrolledList.isScrollRequired())
            mPagerController.displayListFromOffset(preScrolledList.getList(), preScrolledList.startOffsetItemId);
        else
            mPagerController.displayList(preScrolledList.getList());
    }


    private DiffUtil.ItemCallback<CloudItem> diffUtilCallback() {
        return new DiffUtil.ItemCallback<CloudItem>() {
            @Override
            public boolean areItemsTheSame(@NonNull CloudItem oldItem, @NonNull CloudItem newItem) {
                return oldItem.id.equals(newItem.id);
            }

            @Override
            public boolean areContentsTheSame(@NonNull CloudItem oldItem, @NonNull CloudItem newItem) {
                final OpState oldImageOpState = oldItem.getImageState();
                final OpState newImageOpState = newItem.getImageState();

                final OpState oldLinkOpState = oldItem.getDownloadLinkState();
                final OpState newLinkOpState = newItem.getDownloadLinkState();

                if (oldLinkOpState.equals(newLinkOpState)) {
                    return oldImageOpState.equals(newImageOpState);
                } else {
                    return false;
                }
            }
        };
    }
}
