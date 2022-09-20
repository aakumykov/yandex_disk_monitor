package com.github.aakumykov.yandex_disk_monitor.downloaders;

import android.util.Log;

import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.RetrofitRxFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.file_repository.PreviewFileRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class PreviewDownloadManager {

    private static final String TAG = PreviewDownloadManager.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final PreviewFileRepository mFileRepository;
    private final RetrofitRxFileDownloader mFileDownloader;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public PreviewDownloadManager(CloudItemRepository cloudItemRepository,
                                  PreviewFileRepository previewFileRepository,
                                  RetrofitRxFileDownloader fileDownloader
    ) {
        mCloudItemRepository = cloudItemRepository;
        mFileRepository = previewFileRepository;
        mFileDownloader = fileDownloader;
    }

    public void loadPreview(CloudItem cloudItem) {

        if (!OpState.isIdle(cloudItem.getPreviewState()))
            return;

        if (null == cloudItem.previewURL) {
            Log.e(TAG, "CloudItem "+cloudItem+" has no previewURL");
            return;
        }

        File targetFile = mFileRepository.fileFor(cloudItem.fileName);

        mCompositeDisposable.add(
                mFileDownloader.loadFile(cloudItem.previewURL, targetFile)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())

                        .doOnSubscribe(d -> {
                            mCloudItemRepository.setPreviewState(cloudItem, OpState.BUSY);
                        })

                        .subscribeWith(new DisposableSingleObserver<File>() {
                            @Override
                            public void onSuccess(File file) {
                                mCloudItemRepository.setPreviewFilePath(cloudItem, file.getAbsolutePath());
                                mCloudItemRepository.setPreviewState(cloudItem, OpState.SUCCESS);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mCloudItemRepository.markPreviewAsError(cloudItem, ExceptionUtils.getErrorMessage(e));
                            }
                        })
        );
    }

    public void dispose() {
        mCompositeDisposable.dispose();
    }
}
