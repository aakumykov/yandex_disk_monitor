package com.github.aakumykov.yandex_disk_monitor.other;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceManager;

import com.github.aakumykov.yandex_disk_monitor.R;

public class RemoteSharePreferences {

    private volatile static RemoteSharePreferences sOurInstance;

    public static synchronized RemoteSharePreferences getInstance(@NonNull Context context) {
        if (null == sOurInstance)
            sOurInstance = new RemoteSharePreferences(context);
        return sOurInstance;
    }


    @Nullable
    private final String mShareURL;

    public RemoteSharePreferences(@NonNull Context context) {
        checkNotNull(context);

        final String keyShareURL = context.getResources().getString(R.string.PREF_KEY_monitored_share_url);

        mShareURL = PreferenceManager.getDefaultSharedPreferences(context).getString(keyShareURL, null);
    }

    @Nullable
    public String getShareURL() {
        return mShareURL;
    }
}
