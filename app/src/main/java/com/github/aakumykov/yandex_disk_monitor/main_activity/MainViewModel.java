package com.github.aakumykov.yandex_disk_monitor.main_activity;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.page_view_state.ErrorPageState;
import com.github.aakumykov.yandex_disk_monitor.page_view_state.IdlePageState;
import com.github.aakumykov.yandex_disk_monitor.page_view_state.PageState;
import com.github.aakumykov.yandex_disk_monitor.page_view_state.ProgressPageState;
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

public class MainViewModel extends ViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();

    private final MutableLiveData<PageState> mPageStateMutableLiveData =
            new MutableLiveData<>(new IdlePageState());

    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();


    @Override
    protected void onCleared() {
        super.onCleared();
        mCompositeDisposable.dispose();
    }


    private void setIdlePageState() {
        setPageState(new IdlePageState());
    }

    private void setProgressPageState() {
        setPageState(new ProgressPageState());
    }

    private void setErrorPageState(Throwable throwable) {
        setPageState(new ErrorPageState(throwable));
    }

    private void setPageState(PageState viewState) {
        mPageStateMutableLiveData.postValue(viewState);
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
                        .delay(300, TimeUnit.MILLISECONDS)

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

    public LiveData<PageState> getPageState() {
        return mPageStateMutableLiveData;
    }

}
