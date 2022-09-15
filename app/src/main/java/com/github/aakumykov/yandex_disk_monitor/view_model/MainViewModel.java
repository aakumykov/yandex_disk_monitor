package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.util.Log;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.downloaders.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repositories.CloudItemRepository;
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
    private final CloudItemRepository mCloudItemRepository;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final PreviewDownloadManager mPreviewDownloadManager;
    private final DownloadLinkManager mDownloadLinkManager;
    private final ImageDownloadManager mImageDownloadManager;

    public MainViewModel(YandexDiskAdapter yandexDiskAdapter,
                         CloudItemRepository cloudItemRepository,
                         PreviewDownloadManager previewDownloadManager,
                         DownloadLinkManager downloadLinkManager,
                         ImageDownloadManager imageDownloadManager
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadManager = previewDownloadManager;
        mDownloadLinkManager = downloadLinkManager;
        mImageDownloadManager = imageDownloadManager;

        // FIXME: заменить на репозитоний
        mCloudItemRepository.getAllItems().observeForever(this::onItemListChanged);
    }


    @Override
    protected void onCleared() {
        super.onCleared();

        mCloudItemRepository.getAllItems().removeObserver(this::onItemListChanged);

        mCompositeDisposable.dispose();


        mPreviewDownloadManager.dispose();
        mDownloadLinkManager.dispose();
        mImageDownloadManager.dispose();
    }


    public LiveData<List<CloudItem>> getList() {
        return mCloudItemRepository.getAllItems();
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
        mCloudItemRepository.deleteAllItems();
    }


    private void onItemListChanged(List<CloudItem> cloudItemList) {

        for (CloudItem cloudItem : cloudItemList) {

            if (!cloudItem.hasPreview())
                mPreviewDownloadManager.loadPreview(cloudItem);

            if (!cloudItem.hasDownloadLink())
                mDownloadLinkManager.fetchDownloadURLFor(cloudItem);

            if (!cloudItem.hasImage())
                    mImageDownloadManager.downloadImageForItem(cloudItem);
        }
    }

    private void processResourceList(List<Resource> resourceList) {

        List<CloudItem> cloudItemList = resourceList2cloutItemList(resourceList);

        for (CloudItem cloudItem : cloudItemList) {
            if (mCloudItemRepository.hasItem(cloudItem.name)) {
                if (mCloudItemRepository.itemIsChanged(cloudItem)) {
                    mCloudItemRepository.update(cloudItem);
                }
            }
            else {
                // FIXME: перевести на Rx
                try {
                    mCloudItemRepository.addItem(cloudItem);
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
