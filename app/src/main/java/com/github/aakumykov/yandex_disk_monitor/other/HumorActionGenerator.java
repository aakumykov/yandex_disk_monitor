package com.github.aakumykov.yandex_disk_monitor.other;

import android.content.Context;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;

import java.util.Random;

public class HumorActionGenerator {

    private final String[] mActions;

    public HumorActionGenerator(@NonNull Context context) {
        mActions = context.getResources().getStringArray(R.array.humor_actions);
    }

    public String getRandomMessage() {
        return mActions[new Random().nextInt(mActions.length)];
    }
}
