package com.github.aakumykov.yandex_disk_monitor.main_activity;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.list_items.ListItem;
import com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.list_items.ParentDirItem;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class MainViewModel extends BasicViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();
    private static final String ROOT_DIR_PATH = "/";
    private static final String KEY_CURRENT_RESOURCE = "CURRENT_RESOURCE";
    private static final String KEY_CURRENT_PATH = "CURRENT_PATH";
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final MutableLiveData<List<ListItem>> mListMutableLiveData = new MutableLiveData<>();

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final SavedStateHandle mSavedStateHandle;

    @Nullable private String mCurrentResource;
    @Nullable private String mCurrentPath;


    public MainViewModel(YandexDiskAdapter yandexDiskAdapter, SavedStateHandle savedStateHandle) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mSavedStateHandle = savedStateHandle;

        mCurrentResource = mSavedStateHandle.get(KEY_CURRENT_RESOURCE);
        mCurrentPath = mSavedStateHandle.get(KEY_CURRENT_PATH);
    }


    @Override
    protected void onCleared() {
        super.onCleared();
        mCompositeDisposable.dispose();
    }


    public LiveData<List<ListItem>> getList() {
        return mListMutableLiveData;
    }


    public void startWork(String publicResourceKey) {
        loadList(publicResourceKey, null);
    }

    public void startOrContinueWork() {
        if (null == mCurrentResource) {
            Log.d(TAG, "startOrContinueWork: РАБОТАЮ С НУЛЯ");
            startWork("https://disk.yandex.ru/d/4OohquFasKZBE");
        }
        else {
            Log.d(TAG, "startOrContinueWork: НАЙДЕНО СОХРАНЁННОЕ СОСТОЯНИЕ");
            startWork(mCurrentResource);
        }
    }

    public void refreshList() {
        if (null != mCurrentResource)
            loadList(mCurrentResource, null);
    }

    public void onItemClicked(ListItem listItem) {
        if (listItem.isDir())
            openDirectory(listItem.getPath());
    }



    private void loadList(String resourceKey, @Nullable String path) {

        mCompositeDisposable.add(

            mYandexDiskAdapter.listRemoteDir(resourceKey, path)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .doOnSubscribe(d -> {
                        if (null == path)
                            setProgressPageState(R.string.opening_initial_dir);
                        else
                            setProgressPageState(R.string.opening_dir, path);
                    })
                    .subscribeWith(new DisposableSingleObserver<List<ListItem>>() {
                        @Override
                        public void onSuccess(List<ListItem> listItems) {
                            storeCurrentPath(resourceKey, path);
                            setIdlePageState();
                            processItemList(listItems);
                        }

                        @Override
                        public void onError(Throwable e) {
                            setErrorPageState(e);
                        }
                    })
        );
    }

    private void storeCurrentPath(@NonNull String resourceKey, @Nullable String path) {

        checkNotNull(resourceKey);

        mCurrentResource = resourceKey;
        mCurrentPath = path;

        mSavedStateHandle.set(KEY_CURRENT_RESOURCE, resourceKey);
        mSavedStateHandle.set(KEY_CURRENT_PATH, path);
    }

    private void processItemList(List<ListItem> listItems) {

        if (!isRootDir(mCurrentPath))
                listItems.add(0, new ParentDirItem(parentPath(mCurrentPath)));

        mListMutableLiveData.postValue(listItems);
    }

    private boolean isRootDir(@Nullable String path) {

        if (null == path)
            return true;

        return ROOT_DIR_PATH.equals(path);
    }

    private String parentPath(@Nullable String path) {

        if (null == path)
            return ROOT_DIR_PATH;

        String parentPath = path.replaceFirst("[^/]*/?$","");

        if ("".equals(parentPath.trim()))
            parentPath = ROOT_DIR_PATH;

        return parentPath;
    }


    private void openDirectory(String path) {
        loadList(mCurrentResource, path);
    }
}
