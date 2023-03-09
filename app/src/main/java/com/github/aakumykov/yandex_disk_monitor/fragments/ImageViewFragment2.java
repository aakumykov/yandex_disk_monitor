package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageView2Binding;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.PagerController;
import com.github.aakumykov.yandex_disk_monitor.utils.BundleHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;

import java.util.List;

public class ImageViewFragment2 extends BasicFragment implements PagerController.PageChangeListener {

    public static final String ITEM_ID = "ITEM_ID";
    private static final String TAG = ImageViewFragment2.class.getSimpleName();

    private FragmentImageView2Binding mBinding;
    private PagerController mPagerController;

    private ImageViewViewModel mViewModel;

    @Nullable private String mItemId;
    private LiveData<CloudItem> mItemLiveData;
    private Observer<? super CloudItem> mItemObserver;


    public static ImageViewFragment2 create(String itemId) {
        ImageViewFragment2 fragment = new ImageViewFragment2();
        fragment.setArguments(BundleHelper.create(ITEM_ID, itemId));
        return fragment;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mBinding = FragmentImageView2Binding.inflate(inflater, container, false);

        prepareViewModel();
        preparePagerController();
        prepareItemObserver();
        startWork();

        return mBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
        mPagerController.unsetPageChangeListener();
    }


    @Override
    public void onPagerItemChanged(CloudItem cloudItem) {
        mViewModel.setActiveItem(cloudItem);
//        mViewModel.getItem(mItemId).observe(getViewLifecycleOwner(), this::onItemChanged);
    }


    private void prepareViewModel() {
        mViewModel = DaggerViewModelsHelper.get(this, ImageViewViewModel.class);
    }

    private void preparePagerController() {
        mPagerController = new PagerController(mBinding.recyclerView, RecyclerView.HORIZONTAL);
        mPagerController.setPageChangeListener(this);
    }

    private void prepareItemObserver() {
        mItemObserver = new Observer<CloudItem>() {
            @Override
            public void onChanged(CloudItem cloudItem) {
                onItemChanged(cloudItem);
            }
        };
    }


    private void startWork() {

        Bundle arguments = getArguments();
        if (null == arguments) {
            showToast(R.string.ERROR_no_arguments);
            return;
        }

        mItemId = arguments.getString(ITEM_ID, null);
        if (null == mItemId) {
            showToast(R.string.ERROR_no_item_id);
            return;
        }

        /* Запрашиваю у ViewModel список элементов и, когда он придёт, отображаю, сделав активным
        ранее нажатый элемент. */
        subscribeToList();
    }

    private void subscribeToList() {
        mViewModel.getItemList().observe(getViewLifecycleOwner(), this::onListChanged);
    }

    private void onListChanged(List<CloudItem> list) {
        mPagerController.displayListStartingFromItem(list, mItemId);
    }


    private void onItemChanged(CloudItem cloudItem) {
//        mPagerController.updateItem(cloudItem);
        Log.d(TAG, "onItemChanged()");
    }
}
