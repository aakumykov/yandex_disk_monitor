package com.github.aakumykov.yandex_disk_monitor.app_preferences;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.frybits.rx.preferences.rx2.Rx2Preference;
import com.frybits.rx.preferences.rx2.Rx2SharedPreferences;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.UpdateCheckConfig;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import javax.inject.Inject;

import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

@AppScope
public class ObservableAppPreferences implements DefaultLifecycleObserver {

    private static final String TAG = ObservableAppPreferences.class.getSimpleName();

    private final MutableLiveData<UpdateCheckConfig> mUpdateCheckConfigMutableLiveData = new MutableLiveData<>();
    private final Resources mResources;
    @Nullable private final Observable<UpdateCheckConfig> mObservable;
    @Nullable private Disposable mDisposable;

    public LiveData<UpdateCheckConfig> getUpdateCheckConfigLiveData() {
        return mUpdateCheckConfigMutableLiveData;
    }

    @Inject
    public ObservableAppPreferences(Resources resources, SharedPreferences sharedPreferences) {

        mResources = resources;

        Rx2SharedPreferences rxPreferences = Rx2SharedPreferences.create(sharedPreferences);

        final String keyCheckForUpdates = string(R.string.PREF_KEY_check_for_updates);
        final String keyUpdatesCheckInterval = string(R.string.PREF_KEY_updates_checking_interval);
        final String keyNewItemsMaxAge = string(R.string.PREF_KEY_new_items_max_age);

        final Rx2Preference<Boolean> checkForUpdatesPreference = rxPreferences.getBoolean(keyCheckForUpdates, false);
        final Rx2Preference<Integer> intervalPreference = rxPreferences.getInteger(keyUpdatesCheckInterval);
        final Rx2Preference<String> newItemsMaxAgePreference = rxPreferences.getString(keyNewItemsMaxAge);

        final Observable<Boolean> checkForUpdates = checkForUpdatesPreference.asObservable();
        final Observable<Integer> interval = intervalPreference.asObservable();
        final Observable<String> newItemsMaxAge = newItemsMaxAgePreference.asObservable();

        mObservable = Observable.combineLatest(
                        checkForUpdates,
                        interval,
                        newItemsMaxAge,
                        UpdateCheckConfig::new
                )
                .skip(1);
    }

    private String string(@StringRes int strRes) {
        return mResources.getString(strRes);
    }

    @Override
    public void onStart(@NonNull LifecycleOwner owner) {
        if (null != mObservable)
            mObservable.subscribe(new Observer<UpdateCheckConfig>() {
                @Override
                public void onSubscribe(Disposable d) {
                    mDisposable = d;
                }

                @Override
                public void onNext(UpdateCheckConfig notificationsConfig) {
                    mUpdateCheckConfigMutableLiveData.setValue(notificationsConfig);
                }

                @Override
                public void onError(Throwable e) {
                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                }

                @Override
                public void onComplete() {
                    Log.d(TAG, "onComplete() called");
                }
            });
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {
        if (null != mDisposable)
            mDisposable.dispose();
    }

}
