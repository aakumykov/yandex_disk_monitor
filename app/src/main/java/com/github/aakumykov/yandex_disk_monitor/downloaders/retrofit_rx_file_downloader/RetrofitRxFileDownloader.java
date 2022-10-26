package com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.stuff.FileDownloaderAPI;
import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.stuff.ResponseBodyToFileWriter;
import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.stuff.SimpleFileDownloaderAPI;
import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.stuff.TempFileCreator;

import java.io.File;

import io.reactivex.Single;
import io.reactivex.SingleEmitter;
import io.reactivex.SingleOnSubscribe;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;
import okhttp3.ResponseBody;

public class RetrofitRxFileDownloader {

    public static RetrofitRxFileDownloader createDefault() {

        FileDownloaderAPI fileDownloaderAPI = SimpleFileDownloaderAPI.create();

        ResponseBodyToFileWriter bodyToFileWriter = new ResponseBodyToFileWriter();

        TempFileCreator tempFileCreator = new TempFileCreator();

        return new RetrofitRxFileDownloader(
                fileDownloaderAPI,
                bodyToFileWriter,
                tempFileCreator
        );
    }


    private final ResponseBodyToFileWriter mResponseBodyToFileWriter;
    private final TempFileCreator mTempFileCreator;
    private final FileDownloaderAPI mFileDownloaderAPI;


    private RetrofitRxFileDownloader(
            @NonNull FileDownloaderAPI fileDownloaderAPI,
            @NonNull ResponseBodyToFileWriter responseBodyToFileWriter,
            @NonNull TempFileCreator tempFileCreator
    ) {
        mFileDownloaderAPI = checkNotNull(fileDownloaderAPI);
        mResponseBodyToFileWriter = checkNotNull(responseBodyToFileWriter);
        mTempFileCreator = checkNotNull(tempFileCreator);
    }


    public Single<File> loadFile(@NonNull String sourceURL) {

        return Single
                .create(new SingleOnSubscribe<File>() {
                    @Override
                    public void subscribe(SingleEmitter<File> emitter) throws Exception {
                        emitter.onSuccess(mTempFileCreator.createTempFile());
                    }
                })
                .flatMap(new Function<File, SingleSource<? extends File>>() {
                    @Override
                    public SingleSource<? extends File> apply(File file) throws Exception {
                        return loadFile(sourceURL, file);
                    }
                });
    }

    public Single<File> loadFile(@NonNull String sourceURL, @NonNull File targetFile) {

        checkNotNull(sourceURL);
        checkNotNull(targetFile);

        return mFileDownloaderAPI.getFile(sourceURL)
                .flatMap(new Function<ResponseBody, SingleSource<File>>() {
                    @Override
                    public SingleSource<File> apply(ResponseBody responseBody) throws Exception {
                        return mResponseBodyToFileWriter.responseBody2File(responseBody, targetFile);
                    }
                });
    }
}
