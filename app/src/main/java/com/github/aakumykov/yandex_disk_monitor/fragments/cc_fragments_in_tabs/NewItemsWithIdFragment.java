package com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.config.NewItemsConstants;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.BundleHelper;

import java.util.List;

public class NewItemsWithIdFragment extends ItemsGridFragment {

    @Nullable private String mNewItemsId;

    public static NewItemsWithIdFragment create(@NonNull String newItemsId) {
        NewItemsWithIdFragment fragment = new NewItemsWithIdFragment();
        fragment.setArguments(BundleHelper.create(NewItemsConstants.KEY_NEW_ITEMS_ID, newItemsId));
        return fragment;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onStart() {
        super.onStart();
        mNewItemsId = newItemsIdFromArguments();
        if (null == mNewItemsId)
            showError(R.string.ERROR_no_new_items_id);
        else
            hideError();
    }

    @Override
    protected LiveData<List<CloudItem>> getItemsListLiveData() {
        assert null != mNewItemsId;
        return mItemsGridViewModel.getListWithNewItemsId(mNewItemsId);
    }

    @Override
    public String getTitle() {
        return getString(R.string.NEW_ITEMS_FRAGMENT_page_title);
    }
}
