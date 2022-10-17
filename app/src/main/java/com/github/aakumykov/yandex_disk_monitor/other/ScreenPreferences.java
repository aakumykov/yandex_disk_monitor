package com.github.aakumykov.yandex_disk_monitor.other;

import android.content.SharedPreferences;
import android.content.res.Resources;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;

public class ScreenPreferences {

    private final int mPortraitColsCount;
    private final int mLandscapeColsCount;

    public ScreenPreferences(@NonNull Resources resources, @NonNull SharedPreferences sharedPreferences) {

        final int defaultPortraitColsCount = resources.getInteger(R.integer.default_portrait_cols_count);
        final int defaultLandscapeColsCount = resources.getInteger(R.integer.default_landscape_cols_count);

        final String ketPortraitColsCount = resources.getString(R.string.PREF_KEY_portraint_cols_count);
        final String ketLandscapeColsCount = resources.getString(R.string.PREF_KEY_landscape_cols_count);

        mPortraitColsCount = Integer.parseInt(
                sharedPreferences.getString(ketPortraitColsCount, String.valueOf(defaultPortraitColsCount))
        );

        mLandscapeColsCount = Integer.parseInt(
                sharedPreferences.getString(ketLandscapeColsCount, String.valueOf(defaultLandscapeColsCount))
        );
    }


    public int portraitColsCount() {
        return mPortraitColsCount;
    }

    public int landscapeColsCount() {
        return mLandscapeColsCount;
    }
}
