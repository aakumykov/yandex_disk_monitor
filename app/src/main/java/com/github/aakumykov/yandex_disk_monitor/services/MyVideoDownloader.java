package com.github.aakumykov.yandex_disk_monitor.services;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.okhttp_file_downloader.FileDownloader;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;

import javax.inject.Inject;
import javax.inject.Provider;

import io.reactivex.disposables.CompositeDisposable;

public class MyVideoDownloader implements VideoDownloader {

    private static final String TAG = MyVideoDownloader.class.getSimpleName();

    private final FileDownloader mFileDownloader;
    private final VideoLocalDataSource mVideoLocalDataSource;
    private final CloudItemRepository mCloudItemRepository;
    private final CompositeDisposable mCompositeDisposable;

    private boolean mIsCancelled = false;
    @Nullable private ProgressCallback mProgressCallback;

    @Inject
    public MyVideoDownloader(FileDownloader fileDownloader,
                             VideoLocalDataSource videoLocalDataSource,
                             CloudItemRepository cloudItemRepository,
                             @NonNull Provider<CompositeDisposable> compositeDisposableProvider
    ) {
        mFileDownloader = fileDownloader;
        mVideoLocalDataSource = videoLocalDataSource;
        mCloudItemRepository = cloudItemRepository;
        mCompositeDisposable = compositeDisposableProvider.get();
    }


    @Override
    public void startLoadingVideo(@NonNull String itemId) throws VideoDownloaderException {

        final String downloadLink = mCloudItemRepository.getDownloadLink(itemId);
        if (null == downloadLink)
            throw new VideoDownloaderException("Download link is null for item with id: '"+itemId+"'");


        final CloudItem cloudItem = mCloudItemRepository.getItemById(itemId);
        if (null == cloudItem)
            throw new VideoDownloaderException("There is no CloudItem with id: '"+itemId+"'");

        try {
            mIsCancelled = false;

            mCloudItemRepository.markAsVideoDownloadingBusy(itemId);

            mFileDownloader.setProgressCallback(new com.github.aakumykov.okhttp_file_downloader.ProgressCallback() {
                @Override
                public void onProgress(long bytes, long total, float percent) {
                    if (null != mProgressCallback)
                        mProgressCallback.onProgress(percent,bytes,total);
                }

                @Override
                public void onComplete() {

                }
            });

            final File downloadedFile = mFileDownloader.download(downloadLink);

            mVideoLocalDataSource.putFile(downloadedFile, cloudItem);
            mCloudItemRepository.markAsVideoDownloadingSuccess(itemId);
        }
        catch (Exception e) {
            if (mIsCancelled) {
                mCloudItemRepository.markAsVideoDownloadingIdle(itemId);
            }
            else {
                final String errorMsg = ExceptionUtils.getErrorMessage(e);
                mCloudItemRepository.markAsVideoDownloadingError(itemId, errorMsg);
                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            }
        }
    }

    @Override
    public void stopLoadingVideo() {
        mIsCancelled = true;
        mFileDownloader.stopDownloading();
    }

    @Override
    public void setProgressCallback(@NonNull ProgressCallback progressCallback) {
        mProgressCallback = progressCallback;
    }

    @Override
    public void unsetProgressCallback() {
        mProgressCallback = null;
    }

    @Override
    public void release() {
        throw new RuntimeException("Метод не используется в "+TAG);
    }
}
