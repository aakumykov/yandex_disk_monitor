package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.github.aakumykov.yandex_disk_monitor.ItemType;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

public abstract class ErrorViewHolder extends BasicViewHolder {

    private final TextView mErrorLabel;
    private final TextView mErrorDetails;
    protected final CloudItemRepository mCloudItemRepository;

    public ErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                           @NonNull CloudItemRepository cloudItemRepository) {
        super(itemView, itemClickCallback);
        mCloudItemRepository = cloudItemRepository;

        mErrorLabel = itemView.findViewById(R.id.errorLabel);
        mErrorDetails = itemView.findViewById(R.id.errorDetails);
        ((Button)itemView.findViewById(R.id.retryButton)).setOnClickListener(v -> retryAction());
    }

    protected abstract void retryAction();

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        mErrorLabel.setText(errorLabel(cloudItem));
        mErrorDetails.setText(errorDetails());
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {

    }

    private String errorLabel(CloudItem cloudItem) {
        return getString(
                R.string.item_view_error_label_template,
                itemTypeToTextRes(cloudItem)
        );
    }

    protected abstract String errorDetails();

    // FIXME: переделать в абстрактный метод, возвращающий имя элемента
    private String itemTypeToTextRes(CloudItem cloudItem) {
        int strRes = -1;
        final ItemType itemType = cloudItem.itemType;
        switch (itemType) {
            case IMAGE:
                strRes = R.string.item_view_error_label_image;
                break;
            case VIDEO:
                strRes = R.string.item_view_error_label_video;
                break;
            case SPHERIC_IMAGE:
                strRes = R.string.item_view_error_label_panorama;
                break;
            default:
                throw EnumUtils.unknownValueException("Неизвестное значение CloudItem.itemType: "+itemType);
        }
        return getString(strRes);
    }

    private String getString(@StringRes int strRes, String... formatArguments) {
        return itemView.getResources().getString(strRes, formatArguments);
    }
}
