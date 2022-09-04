package com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.stuff;

import io.reactivex.Single;
import okhttp3.ResponseBody;
import retrofit2.http.GET;
import retrofit2.http.Url;

public interface FileDownloaderAPI {

    @GET()
    Single<ResponseBody> getFile(@Url String url);
}
