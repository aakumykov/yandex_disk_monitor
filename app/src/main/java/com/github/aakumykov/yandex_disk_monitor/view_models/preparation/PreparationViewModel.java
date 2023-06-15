package com.github.aakumykov.yandex_disk_monitor.view_models.preparation;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.config.LimitsConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.yandex_disk_utils.share_info_fetcher.YandexDiskShareInfoFetcher;

import java.util.List;
import java.util.stream.Collectors;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class PreparationViewModel extends ViewModel {

    private static final String TAG = PreparationViewModel.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final YandexDiskCloudAdapter mYandexDiskCloudAdapter;
    private final CloudItemRepository mCloudItemRepository;

    private int mCurrentOffset = 0;

    // TODO: DI
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final MutableLiveData<OpState> mOperationStateLiveData = new MutableLiveData<>();
    private final MutableLiveData<TextMessage> mProgressMessageLiveData = new MutableLiveData<>();
    private final MutableLiveData<TextMessage> mErrorMessageLiveData = new MutableLiveData<>();

    public PreparationViewModel(AppPreferences appPreferences,
                                YandexDiskCloudAdapter yandexDiskCloudAdapter,
                                CloudItemRepository cloudItemRepository
    ) {
        mAppPreferences = appPreferences;
        mYandexDiskCloudAdapter = yandexDiskCloudAdapter;
        mCloudItemRepository = cloudItemRepository;

        mOperationStateLiveData.setValue(OpState.IDLE);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mCompositeDisposable.dispose();
    }


    public LiveData<OpState> getOperationStateLiveData() {
        return mOperationStateLiveData;
    }

    public LiveData<TextMessage> getProgressMessageLiveDate() {
        return mProgressMessageLiveData;
    }

    public LiveData<TextMessage> getErrorMessageLiveDate() {
        return mErrorMessageLiveData;
    }

    public void startWork() {
        final String resourceKey = mAppPreferences.getResourceKey();

        if (null == resourceKey) {
            setErrorState(R.string.ERROR_there_is_no_resource_key);
            return; }

        loadAllItemsFromResource(resourceKey);
    }


    // FIXME: shareName не уникально
    private void loadAllItemsFromResource(@NonNull final String key) {

        final YandexDiskRequestParams requestParams = new YandexDiskRequestParams(key, null);

        final Disposable disposable = mYandexDiskCloudAdapter.getList(
                        requestParams,
                        mCurrentOffset,
                        LimitsConfig.PREPARATION_LOADING_PORTION_SIZE,
                        true
                )

                .doOnTerminate(() -> {
                    String shareName = new YandexDiskShareInfoFetcher().getShareName(key);
                    mAppPreferences.setShareName(shareName);
                })

                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())

                .doOnSubscribe(s -> {
                    setProgressState(R.string.preparing_app_to_work);
                })

                .subscribeWith(new DisposableSingleObserver<List<CloudItem>>() {
                    @Override
                    public void onSuccess(List<CloudItem> cloudItemList) {
//                        saveAndLoadMore(cloudItemList, key);
                        saveSkippingDirs(cloudItemList, key);
                    }

                    @Override
                    public void onError(Throwable e) {
                        setErrorState(e);
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });

        mCompositeDisposable.add(disposable);
    }

    private void saveSkippingDirs(List<CloudItem> originalList, String publicResourceKey) {

        mCloudItemRepository.addList(originalList);

        final List<CloudItem> filteredList = originalList.stream()
                .filter(cloudItem -> !cloudItem.isDir)
                .collect(Collectors.toList());

        if (filteredList.size() < LimitsConfig.PREPARATION_LOADING_PORTION_SIZE) {
            mCurrentOffset += originalList.size();
            loadAllItemsFromResource(publicResourceKey);
        }
        else {
            mAppPreferences.setPreparationIsDone(true);
            setSuccessState();
        }
    }

    private void saveAndLoadMore(List<CloudItem> cloudItemList, String resourceKey) {

        mCloudItemRepository.addList(cloudItemList);

        final int listSize = cloudItemList.size();
        if (listSize > 0) {
            mCurrentOffset += listSize;
            loadAllItemsFromResource(resourceKey);
        }
        else {
            mAppPreferences.setPreparationIsDone(true);
            setSuccessState();
        }
    }


    private void setSuccessState() {
        mOperationStateLiveData.setValue(OpState.SUCCESS);
    }

    private void setProgressState(@StringRes int stringRes) {
        mOperationStateLiveData.setValue(OpState.BUSY);
        mProgressMessageLiveData.postValue(new SimpleTextMessage(stringRes));
    }

    private void setErrorState(Throwable e) {
        mOperationStateLiveData.setValue(OpState.ERROR);
        mErrorMessageLiveData.postValue(new SimpleTextMessage(ExceptionUtils.getErrorMessage(e)));
    }

    private void setErrorState(@StringRes int stringRes) {
        mOperationStateLiveData.setValue(OpState.ERROR);
        mErrorMessageLiveData.postValue(new SimpleTextMessage(stringRes));
    }

}
