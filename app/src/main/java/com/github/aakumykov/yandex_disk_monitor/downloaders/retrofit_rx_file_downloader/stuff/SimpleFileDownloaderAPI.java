package com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.stuff;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;

public class SimpleFileDownloaderAPI {

    private static final String DEFAULT_STUB_BASE_URL = "http://stub.base.url";

    public static FileDownloaderAPI create() {
        return create(DEFAULT_STUB_BASE_URL);
    }

    /**
     * @param stubBaseUrl Must be valid http(s) URL!
     * @return Instance of FileDownloaderAPI.
     */
    public static FileDownloaderAPI create(@NonNull String stubBaseUrl) {

        checkNotNull(stubBaseUrl);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(stubBaseUrl)
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .build();

        return retrofit.create(FileDownloaderAPI.class);
    }


}
