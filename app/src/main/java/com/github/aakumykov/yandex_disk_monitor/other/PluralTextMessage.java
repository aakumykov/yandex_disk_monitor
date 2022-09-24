package com.github.aakumykov.yandex_disk_monitor.other;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.PluralsRes;

import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;

public class PluralTextMessage implements TextMessage {

    @PluralsRes private final int mPluralRes;
    private final int mQuantity;

    public PluralTextMessage(@PluralsRes int pluralRes, int quantity) {
        mPluralRes = pluralRes;
        mQuantity = quantity;
    }

    @Override
    public String getText(@NonNull Context context) {
        return context.getResources().getQuantityString(mPluralRes, mQuantity, mQuantity);
    }
}
