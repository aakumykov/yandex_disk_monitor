package com.github.aakumykov.yandex_disk_monitor.utils;

import android.os.Bundle;

public class BundleHelper {

    public static Bundle create(String key, String value) {
        Bundle bundle = new Bundle();
        bundle.putString(key, value);
        return bundle;
    }
}
