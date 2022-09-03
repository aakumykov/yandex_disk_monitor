package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.util.Log;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.ItemRepository;
import com.github.aakumykov.yandex_disk_monitor.PreviewManager;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.MD5;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.util.List;
import java.util.stream.Collectors;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class MainViewModel extends BasicViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();

    private final YandexDiskAdapter mYandexDiskAdapter;
    // TODO: переименовать в CloudItemRepository
    private final ItemRepository mItemRepository;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final PreviewManager mPreviewManager;
    private final DownloadLinkManager mDownloadLinkManager;

    public MainViewModel(YandexDiskAdapter yandexDiskAdapter,
                         ItemRepository itemRepository,
                         PreviewManager previewManager,
                         DownloadLinkManager downloadLinkManager
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mItemRepository = itemRepository;
        mPreviewManager = previewManager;
        mDownloadLinkManager = downloadLinkManager;

        // FIXME: заменить на репозитоний
        mItemRepository.getAllItems().observeForever(this::onItemListChanged);
    }


    @Override
    protected void onCleared() {
        super.onCleared();
        mItemRepository.getAllItems().removeObserver(this::onItemListChanged);
        mCompositeDisposable.dispose();
        mPreviewManager.dispose();
    }


    private void onItemListChanged(List<CloudItem> cloudItemList) {

        for (CloudItem cloudItem : cloudItemList) {

            if (!cloudItem.hasPreview())
                mPreviewManager.loadPreview(cloudItem);

            if (!cloudItem.hasDownloadURL())
                mDownloadLinkManager.fetchDownloadURLFor(cloudItem);

            /*else
                if (!cloudItem.hasImage())
                    mImageManager.loadImage(cloudItem);*/
        }
    }


    private void getDownloadURL(CloudItem item) {

        /*mItemsDAO.markAsProcessing(item, mSessionId);

        mCompositeDisposable.add(
                mYandexDiskAdapter.getDownloadLink(item.resourceKey, item.path)
                .subscribeOn(Schedulers.io())
                        .subscribeWith(new DisposableSingleObserver<String>() {
                            @Override
                            public void onSuccess(String url) {
                                mItemsDAO.markHasDownloadURL(item, url);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mItemsDAO.markHasError(item, ExceptionUtils.getErrorMessage(e));
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );*/
    }

    private void downloadImage(CloudItem cloudItem) {

        // TODO: заменить mRxFileDownloader на интерфейс

        /*mItemsDAO.markAsProcessing(cloudItem, mSessionId);

        if (null != cloudItem.downloadURL)
            mCompositeDisposable.add(
                    mRxFileDownloader.loadFile(cloudItem.downloadURL)
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread())

                            .subscribeWith(new DisposableSingleObserver<File>() {
                                @Override
                                public void onSuccess(File file) {
                                    Log.d(TAG, "Файл загружен: "+file);
                                    mItemsDAO.markHasLocalFile(cloudItem, file.getAbsolutePath());
                                }

                                @Override
                                public void onError(Throwable e) {
                                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                                    mItemsDAO.markHasError(cloudItem, ExceptionUtils.getErrorMessage(e));
                                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                                }
                            })
            );
        else
            Log.e(TAG, "downloadImage: item hs no downloadURL: "+cloudItem);*/
    }



    public LiveData<List<CloudItem>> getList() {
        return mItemRepository.getAllItems();
    }

    public void refreshList() {

        mCompositeDisposable.add(

            mYandexDiskAdapter
                    .listRemoteDirNative("https://disk.yandex.ru/d/nYrrXKyv9cGUfQ", null)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .doOnSubscribe(d -> {
                        setProgressPageState(R.string.refreshing_list);
                    })
                    .subscribeWith(new DisposableSingleObserver<List<Resource>>() {
                        @Override
                        public void onSuccess(List<Resource> resourceList) {
                            setIdlePageState();
                            processResourceList(resourceList);
                        }

                        @Override
                        public void onError(Throwable e) {
                            setErrorPageState(e);
                        }
                    })
        );
    }

    public void clearDB() {
        mItemRepository.deleteAllItems();
    }


    private void processResourceList(List<Resource> resourceList) {

        List<CloudItem> cloudItemList = resourceList2cloutItemList(resourceList);

        for (CloudItem cloudItem : cloudItemList) {
            if (mItemRepository.hasItem(cloudItem.name)) {
                if (mItemRepository.itemIsChanged(cloudItem)) {
                    mItemRepository.update(cloudItem);
                }
            }
            else {
                // FIXME: перевести на Rx
                try {
                    mItemRepository.addItem(cloudItem);
                }
                catch (Exception e) {
                    Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                }
            }
        }
    }

    private List<CloudItem> resourceList2cloutItemList(List<Resource> resourceList) {

        return resourceList.stream().map(resource -> {

            String fileName = MD5.hash(resource.getName() + resource.getModified());

            return new CloudItem(resource.getName(),
                            resource.isDir(),
                            resource.getPublicKey(),
                            resource.getPath().getPath(),
                            resource.getPreview(),
                            resource.getCreated().getTime(),
                            resource.getModified().getTime(),
                            fileName
                    );
            })
            .collect(Collectors.toList());
    }

}
