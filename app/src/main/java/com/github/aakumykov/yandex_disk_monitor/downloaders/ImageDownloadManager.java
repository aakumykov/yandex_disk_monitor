package com.github.aakumykov.yandex_disk_monitor.downloaders;

import android.util.Log;

import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.RetrofitRxFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class ImageDownloadManager {

    private static final String TAG = ImageDownloadManager.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final ImageFileRepository mImageFileRepository;
    private final RetrofitRxFileDownloader mFileDownloader;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public ImageDownloadManager(CloudItemRepository cloudItemRepository,
                                ImageFileRepository imageFileRepository,
                                RetrofitRxFileDownloader fileDownloader
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageFileRepository = imageFileRepository;
        mFileDownloader = fileDownloader;
    }

    public void downloadImageForItem(CloudItem cloudItem) {

        if (!OpState.isIdle(cloudItem.getImageState()))
            return;

        if (null == cloudItem.getDownloadLink()) {
            Log.e(TAG, "CloudItem "+cloudItem+" has no image link to download image.");
            return;
        }

        File targetFile = mImageFileRepository.fileFor(cloudItem.fileName);

        mCompositeDisposable.add(
                mFileDownloader.loadFile(cloudItem.getDownloadLink(), targetFile)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())

                        .doOnSubscribe(d -> {
                            mCloudItemRepository.markAsImageLoadingBusy(cloudItem);
                        })

                        .subscribeWith(new DisposableSingleObserver<File>() {
                            @Override
                            public void onSuccess(File file) {
                                mCloudItemRepository.markAsImageLoadingSuccess(cloudItem, file);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mCloudItemRepository.markAsImageLoadingError(cloudItem, ExceptionUtils.getErrorMessage(e));
                                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                            }
                        })
        );
    }

    public void dispose() {
        mCompositeDisposable.dispose();
    }
}
