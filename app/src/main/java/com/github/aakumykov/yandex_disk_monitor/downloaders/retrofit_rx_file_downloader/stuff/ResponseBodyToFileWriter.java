package com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.stuff;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.Callable;

import io.reactivex.Single;
import okhttp3.ResponseBody;

public class ResponseBodyToFileWriter {

    private static final int DEFAULT_FILE_READER_BUFFER_SIZE = 1024;
    private final int mFileReaderBufferSize;

    public ResponseBodyToFileWriter() {
        mFileReaderBufferSize = DEFAULT_FILE_READER_BUFFER_SIZE;

    }

    public ResponseBodyToFileWriter(int fileReaderBufferSize) {
        mFileReaderBufferSize = fileReaderBufferSize;
    }


    public Single<File> responseBody2File(@NonNull ResponseBody responseBody,
                                          @NonNull File targetFile) {

        checkNotNull(responseBody);
        checkNotNull(targetFile);

        return Single.fromCallable(new Callable<File>() {
            @Override
            public File call() throws Exception {

                try (InputStream inputStream = responseBody.byteStream();
                     OutputStream outputStream = new FileOutputStream(targetFile))
                {
                    byte[] buffer = new byte[mFileReaderBufferSize];
                    int readedBytesCount;

                    // FIXME: почему смещение = 0 ?
                    while (-1 != (readedBytesCount = inputStream.read(buffer)))
                        outputStream.write(buffer, 0, readedBytesCount);

                    outputStream.flush();

                    return targetFile;
                }
            }
        });
    }
}
