package com.github.aakumykov.yandex_disk_monitor.main_activity;

import android.util.Log;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import io.reactivex.Single;
import io.reactivex.SingleEmitter;
import io.reactivex.SingleOnSubscribe;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class MainViewModel extends BasicViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();

    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();


    @Override
    protected void onCleared() {
        super.onCleared();
        mCompositeDisposable.dispose();
    }


    public void startWork() {

        mCompositeDisposable.add(
                Single.create(new SingleOnSubscribe<Boolean>() {
                            @Override
                            public void subscribe(SingleEmitter<Boolean> emitter) throws Exception {
                                if (new Random().nextBoolean()) {
                                    emitter.onSuccess(true);
                                }
                                else
                                    emitter.onError(new RuntimeException());
                            }
                        })
                        .delay(3000, TimeUnit.MILLISECONDS)

                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())

                        .doOnSubscribe(new Consumer<Disposable>() {
                            @Override
                            public void accept(Disposable disposable) throws Exception {
                                setProgressPageState();
                            }
                        })

                        .subscribeWith(new DisposableSingleObserver<Boolean>() {
                            @Override
                            public void onSuccess(Boolean aBoolean) {
                                setIdlePageState();
                            }

                            @Override
                            public void onError(Throwable e) {
                                setErrorPageState(e);
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );
    }


}
