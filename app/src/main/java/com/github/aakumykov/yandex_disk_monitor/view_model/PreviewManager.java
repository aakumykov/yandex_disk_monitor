package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.util.Log;

import com.github.aakumykov.yandex_disk_monitor.file_repository.FileRepository;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.OpState;
import com.github.aakumykov.yandex_disk_monitor.retrofit_rx_file_downloader.RetrofitRxFileDownloader;

import java.io.File;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class PreviewManager {

    private static final String TAG = PreviewManager.class.getSimpleName();
    private final ItemRepository mItemRepository;
    private final FileRepository mFileRepository;
    private final RetrofitRxFileDownloader mFileDownloader;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public PreviewManager(ItemRepository itemRepository,
                          FileRepository previewFileRepository,
                          RetrofitRxFileDownloader fileDownloader
    ) {
        mItemRepository = itemRepository;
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
                            mItemRepository.setPreviewState(cloudItem.name, OpState.BUSY);
                        })

                        .subscribeWith(new DisposableSingleObserver<File>() {
                            @Override
                            public void onSuccess(File file) {
                                mItemRepository.setPreviewFilePath(cloudItem.name, file.getAbsolutePath());
                                mItemRepository.setPreviewState(cloudItem.name, OpState.SUCCESS);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mItemRepository.setPreviewState(cloudItem.name, OpState.ERROR);
                                mItemRepository.clearPreviewFilePath(cloudItem.name);
                            }
                        })
        );
    }

    public void dispose() {
        mCompositeDisposable.dispose();
    }
}
