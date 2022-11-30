package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import android.util.Log;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class ImageViewViewModel extends ViewModel {

    private static final String TAG = ImageViewViewModel.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final SoundRemoteDataSource mSoundRemoteDataSource;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final MutableLiveData<String> mSoundURLMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<TextMessage> mSoundErrorMessageMutableLiveData = new MutableLiveData<>();


    public ImageViewViewModel(CloudItemRepository cloudItemRepository,
                              SoundRemoteDataSource soundRemoteDataSource
    ) {
        mCloudItemRepository = cloudItemRepository;
        mSoundRemoteDataSource = soundRemoteDataSource;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mCompositeDisposable.dispose();
    }


    public LiveData<TextMessage> getSoundErrorMessageLiveData() {
        return mSoundErrorMessageMutableLiveData;
    }

    public LiveData<String> getSoundURLLiveData() {
        return mSoundURLMutableLiveData;
    }


    public void startWork(String itemId) {

        if (null == itemId) {
            setSoundErrorMessage(R.string.error_there_is_no_item_id);
            Log.e(TAG, "Item is is null");
            return;
        }

        /*@Nullable
        CloudItem cloudItem = mCloudItemRepository.getItem(itemId);
        if (null == cloudItem) {
            setSoundErrorMessage(R.string.error_there_is_no_item);
            Log.e(TAG, "CloudItem with id '"+itemId+"' is null");
            return;
        }*/

        mCompositeDisposable.add(
                Single.fromCallable(() -> mSoundRemoteDataSource.getSoundDownloadingURL(itemId))
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeWith(new DisposableSingleObserver<String>() {
                            @Override
                            public void onSuccess(String s) {
                                sendSoundURL(s);
                            }

                            @Override
                            public void onError(Throwable e) {
                                setSoundErrorMessage(e);
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );
    }


    private void sendSoundURL(String soundURL) {
        mSoundURLMutableLiveData.postValue(soundURL);
    }

    private void setSoundErrorMessage(@StringRes int stringRes) {
        mSoundErrorMessageMutableLiveData.setValue(new SimpleTextMessage(stringRes));
    }

    private void setSoundErrorMessage(Throwable throwable) {
        mSoundErrorMessageMutableLiveData.setValue(new SimpleTextMessage(throwable));
    }
}
