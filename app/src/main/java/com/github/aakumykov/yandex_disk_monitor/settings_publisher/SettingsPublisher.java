package com.github.aakumykov.yandex_disk_monitor.settings_publisher;

import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class SettingsPublisher {

    private volatile static SettingsPublisher sOurInstance;
    private final Map<String, SettingsProvider<? extends SettingsEntity>> mSettingsRegistry = new HashMap<>();


    public synchronized static SettingsPublisher getInstance() {
        if (null == sOurInstance)
            sOurInstance = new SettingsPublisher();
        return sOurInstance;
    }

    private SettingsPublisher() {}


    public void addProvider(final String tag, final SettingsProvider<? extends SettingsEntity> settingsProvider) {
        mSettingsRegistry.put(tag, settingsProvider);
    }

    public LiveData<? extends SettingsEntity> getSettingLiveData(final String tag) {
        return mSettingsRegistry.get(tag).getLiveData();
    }

    public void processPreferencesChange(final SharedPreferences sharedPreferences, final String changedKey) {

        List<? extends SettingsProvider<? extends SettingsEntity>> settingsProviderList =
                mSettingsRegistry.values().stream().filter(new Predicate<SettingsProvider<? extends SettingsEntity>>() {
                    @Override
                    public boolean test(SettingsProvider<? extends SettingsEntity> settingsProvider) {
                        return settingsProvider.isConsumes(changedKey);
                    }
                })
                .collect(Collectors.toList());

        for (SettingsProvider<? extends SettingsEntity> provider : settingsProviderList)
            provider.update(sharedPreferences, changedKey);
    }
}
