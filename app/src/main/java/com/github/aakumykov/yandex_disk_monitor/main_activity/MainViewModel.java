package com.github.aakumykov.yandex_disk_monitor.main_activity;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.ListItem;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.ParentDirItem;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class MainViewModel extends BasicViewModel {

    private static final String ROOT_DIR_PATH = "/";
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final MutableLiveData<List<ListItem>> mListMutableLiveData = new MutableLiveData<>();

    private final YandexDiskAdapter mYandexDiskAdapter;
    @Nullable private String mCurrentResourceKey;
    @Nullable private String mCurrentPath;


    public MainViewModel(YandexDiskAdapter yandexDiskAdapter) {
        mYandexDiskAdapter = yandexDiskAdapter;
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


    private void loadList(String resourceKey, @Nullable String path) {

        mCompositeDisposable.add(

            mYandexDiskAdapter.getListRemoteDir(resourceKey, path)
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
                            mCurrentResourceKey = resourceKey;
                            mCurrentPath = path;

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

    public void refreshList() {
        if (null != mCurrentResourceKey)
        loadList(mCurrentResourceKey, null);
    }


    public void onItemClicked(ListItem listItem) {
        if (listItem.isDir())
            openDirectory(listItem.getPath());
    }


    private void openDirectory(String path) {
        loadList(mCurrentResourceKey, path);
    }
}
