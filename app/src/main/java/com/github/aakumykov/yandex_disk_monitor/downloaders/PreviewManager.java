package com.github.aakumykov.yandex_disk_monitor.downloaders;

import android.util.Log;

import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.RetrofitRxFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repositories.ItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repositories.file_repository.PreviewFileRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class PreviewManager {

    private static final String TAG = PreviewManager.class.getSimpleName();
    private final ItemRepository mItemRepository;
    private final PreviewFileRepository mFileRepository;
    private final RetrofitRxFileDownloader mFileDownloader;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public PreviewManager(ItemRepository itemRepository,
                          PreviewFileRepository previewFileRepository,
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
                            mItemRepository.setPreviewState(cloudItem, OpState.BUSY);
                        })

                        .subscribeWith(new DisposableSingleObserver<File>() {
                            @Override
                            public void onSuccess(File file) {
                                mItemRepository.setPreviewFilePath(cloudItem, file.getAbsolutePath());
                                mItemRepository.setPreviewState(cloudItem, OpState.SUCCESS);
                            }

                            @Override
                            public void onError(Throwable e) {
                                mItemRepository.markPreviewAsError(cloudItem, ExceptionUtils.getErrorMessage(e));
                            }
                        })
        );
    }

    public void dispose() {
        mCompositeDisposable.dispose();
    }
}
