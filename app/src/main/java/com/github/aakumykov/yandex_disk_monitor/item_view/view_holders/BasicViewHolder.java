package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class BasicViewHolder extends RecyclerView.ViewHolder {

    private static final String TAG = BasicViewHolder.class.getSimpleName();

    // TODO: переделать в метод rootView()
    private final View mRootView;
    private final TextView mFileNameView;
    private final TextView mErrorMessageView;
    private CloudItem mCurrentItem;
    protected final ItemClickCallback mItemClickCallback;


    public BasicViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView);

        mItemClickCallback = itemClickCallback;

        mFileNameView = itemView.findViewById(R.id.fileNameView);
        mErrorMessageView = itemView.findViewById(R.id.errorMessageView);

        mRootView = itemView.findViewById(R.id.rootView);
    }


    @CallSuper
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        Log.d(TAG, "fillAfterBinding()");

        mCurrentItem = cloudItem;

        mRootView.setOnClickListener(v -> mItemClickCallback.onRootViewClicked(mCurrentItem));

        storeViewHolderAndItemInItemView(cloudItem);


        displayFileName(cloudItem);

//        displayCommentPlayerIfCommentExists();
    }

//    private void displayCommentPlayerIfCommentExists() {
//
//    }


    private void displayFileName(CloudItem cloudItem) {
        // TODO: что отображать, если нет имени файла?
        if (null != mFileNameView)
            mFileNameView.setText(cloudItem.fileName);
    }


    /**
     * Объекты из этих тегов используются внешней библиотекой pager_recyclerview.
     */
    private void storeViewHolderAndItemInItemView(CloudItem cloudItem) {
        itemView.setTag(R.id.key_view_holder, this);
        itemView.setTag(R.id.key_view_holder_payload, cloudItem);
    }


    protected CloudItem getCurrentItem() {
        return mCurrentItem;
    }


    @Nullable
    protected TextView errorMessageView() {
        return mErrorMessageView;
    }


    protected String getString(@StringRes int strRes) {
        return itemView.getResources().getString(strRes);
    }
    protected String getString(@StringRes int strRes, Object... formatArguments) {
        return itemView.getResources().getString(strRes, formatArguments);
    }


    protected void showToast(@StringRes int strRes) {
        showToast(getString(strRes));
    }
    protected void showToast(String text) {
        Toast.makeText(itemView.getContext(), text, Toast.LENGTH_SHORT).show();
    }

    // TODO: сделать логичнее
    protected void showErrorMessage(String errorMsg) {
        mErrorMessageView.setText(errorMsg);
        showView(mErrorMessageView);
    }
    protected void hideErrorMessage() {
        mErrorMessageView.setText("");
        hideView(mErrorMessageView);
    }


    protected void showView(@Nullable View view) {
        if (null != view)
            view.setVisibility(View.VISIBLE);
    }
    protected void hideView(@Nullable View view) {
        if (null != view)
            view.setVisibility(View.GONE);
    }


    public abstract void prepareOnPageChange();
    public abstract void releaseOnPageChange();
}
