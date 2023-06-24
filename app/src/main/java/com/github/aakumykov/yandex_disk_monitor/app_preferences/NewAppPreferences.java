package com.github.aakumykov.yandex_disk_monitor.app_preferences;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.frybits.rx.preferences.rx2.Rx2SharedPreferences;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.UpdatesCheckPreference;
import com.github.aakumykov.yandex_disk_monitor.config.UpdatesCheckConfig;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import javax.inject.Inject;

import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

public class NewAppPreferences extends SharedAppPreferences {

    private static final String TAG = NewAppPreferences.class.getSimpleName();

    public MutableLiveData<UpdatesCheckPreference> mUpdatesCheckPreferenceMutableLiveData =
            new MutableLiveData<>();


    @Inject
    public NewAppPreferences(Context context, SharedPreferences sharedPreferences) {
        super(context, sharedPreferences);

        final Rx2SharedPreferences rx2SharedPreferences = Rx2SharedPreferences.create(sharedPreferences);

        final Observable<Boolean> updatesCheckEnabled = rx2SharedPreferences
                .getBoolean(string(R.string.PREF_KEY_check_for_updates), UpdatesCheckConfig.DEFAULT_UPDATES_CHECK_ENABLED)
                .asObservable()
                /*.skip(1)*/;

        final Observable<Integer> updatesCheckInterval = rx2SharedPreferences
                .getInteger(string(R.string.PREF_KEY_updates_checking_interval), UpdatesCheckConfig.DEFAULT_UPDATES_CHECK_INTERVAL_MINUTES)
                .asObservable()
                /*.skip(1)*/;

        final Observable<String> newItemsMaxAgeString = rx2SharedPreferences
                .getString(string(R.string.PREF_KEY_new_items_max_age), string(R.string.default_new_items_max_age))
                .asObservable()
                /*.skip(1)*/;

        Observable.combineLatest(
                        updatesCheckEnabled,
                        updatesCheckInterval,
                        newItemsMaxAgeString,
                        UpdatesCheckPreference::new
                )
/*
                .distinctUntilChanged(new BiPredicate<UpdatesCheckPreference, UpdatesCheckPreference>() {
                    @Override
                    public boolean test(UpdatesCheckPreference ucp1, UpdatesCheckPreference ucp2) throws Exception {
                        if (ucp1.isEnabled() != ucp2.isEnabled())
                            return true;

                        if (ucp1.getInterval() != ucp2.getInterval())
                            return true;

                        if (ucp1.getNewItemsMaxAge() != ucp2.getNewItemsMaxAge())
                            return true;

                        return false;
                    }
                })
*/
//                .skip(1)
                .subscribe(new Observer<UpdatesCheckPreference>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(UpdatesCheckPreference updatesCheckConfig) {
                        mUpdatesCheckPreferenceMutableLiveData.setValue(updatesCheckConfig);
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }

                    @Override
                    public void onComplete() {
                        Log.d(TAG, "onComplete: ");
                    }
                });
    }

    public LiveData<UpdatesCheckPreference> getUpdateCheckPreference() {
        return mUpdatesCheckPreferenceMutableLiveData;
    }


}
