package com.github.aakumykov.yandex_disk_monitor.other;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.tools.ResourceKeySupplier;

public class RemoteSharePreferences implements ResourceKeySupplier {

    private volatile static RemoteSharePreferences sOurInstance;
    private final SharedPreferences mSharedPreferences;
    private final String mKeyResourceKey;

    public static synchronized RemoteSharePreferences getInstance(@NonNull Context context) {
        if (null == sOurInstance)
            sOurInstance = new RemoteSharePreferences(context);
        return sOurInstance;
    }

    public RemoteSharePreferences(@NonNull Context context) {
        checkNotNull(context);
        mKeyResourceKey = context.getResources().getString(R.string.PREF_KEY_monitored_share_url);
        mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
    }

    @Nullable
    public String getResourceKey() {
        return mSharedPreferences.getString(mKeyResourceKey, null);
    }
}
