package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.util.Log;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.file_repository.FileRepository;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.OpState;
import com.github.aakumykov.yandex_disk_monitor.retrofit_rx_file_downloader.RetrofitRxFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.room.dao.CloudItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.utils.MD5;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.functions.Function;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class MainViewModel extends BasicViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final CloudItemsDAO mItemsDAO;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final RetrofitRxFileDownloader mRxFileDownloader;
    private final FileRepository mPreviewFileRepository;


    public MainViewModel(YandexDiskAdapter yandexDiskAdapter,
                         CloudItemsDAO itemsDAO,
                         RetrofitRxFileDownloader rxFileDownloader,
                         FileRepository previewFileRepository
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mItemsDAO = itemsDAO;
        mRxFileDownloader = rxFileDownloader;
        mPreviewFileRepository = previewFileRepository;

        mItemsDAO.getAllItems().observeForever(this::onItemListChanged);
    }


    @Override
    protected void onCleared() {
        super.onCleared();
        mItemsDAO.getAllItems().removeObserver(this::onItemListChanged);
        mCompositeDisposable.dispose();
    }


    private void onItemListChanged(List<CloudItem> cloudItemList) {
        for (CloudItem cloudItem : cloudItemList)
            processItem(cloudItem);
    }


    private void processItem(CloudItem cloudItem) {
        downloadPreview(cloudItem);
    }

    private void downloadPreview(CloudItem cloudItem) {

        if (OpState.isIdle(cloudItem.getPreviewState())) {

            if (null != cloudItem.previewURL) {

                mItemsDAO.setPreviewState(cloudItem, OpState.BUSY);

                mCompositeDisposable.add(
                        mRxFileDownloader.loadFile(cloudItem.previewURL)
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())

                                .flatMap(new Function<File, SingleSource<File>>() {
                                    @Override
                                    public SingleSource<File> apply(File file) throws Exception {
                                        return Single.create(emitter -> {
                                            File savedFile = mPreviewFileRepository.putFile(file, cloudItem.fileName);

                                            if (null != savedFile)
                                                emitter.onSuccess(savedFile);
                                            else
                                                emitter.onError(new RuntimeException("Файл не был сохранён"));
                                        });
                                    }
                                })

                                .subscribeWith(new DisposableSingleObserver<File>() {
                                    @Override
                                    public void onSuccess(File file) {
                                        mItemsDAO.setPreviewState(cloudItem, OpState.SUCCESS);
                                        mItemsDAO.setPreviewFilePath(cloudItem, file.getAbsolutePath());
                                    }

                                    @Override
                                    public void onError(Throwable e) {
                                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                                        mItemsDAO.setPreviewState(cloudItem, OpState.ERROR);
                                        mItemsDAO.setPreviewFilePath(cloudItem, null);
                                    }
                                })
                );
            }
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
        return mItemsDAO.getAllItems();
        /*return Transformations.map(
                mItemsDAO.getAllItems(),
                new androidx.arch.core.util.Function<List<CloudItem>, List<CloudItem>>() {
                    @Override
                    public List<CloudItem> apply(List<CloudItem> inputList) {
                        return inputList.stream().peek(cloudItem -> {
                            File previewFile = mPreviewFileRepository.getFile(cloudItem.fileName);
                            if (null != previewFile)
                                cloudItem.setPreviewFilePath(previewFile.getAbsolutePath());
                        })
                        .collect(Collectors.toList());
                    }
                }
        );*/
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
        mItemsDAO.deleteAllItems();
    }


    private void processResourceList(List<Resource> resourceList) {

        List<CloudItem> cloudItemList = resourceList2cloutItemList(resourceList);

        for (CloudItem cloudItem : cloudItemList) {
            if (mItemsDAO.hasItem(cloudItem.name)) {
                if (mItemsDAO.itemIsChanged(cloudItem)) {
                    mItemsDAO.update(cloudItem);
                }
            }
            else {
                // FIXME: перевести на Rx
                try {
                    mItemsDAO.addItem(cloudItem);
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
