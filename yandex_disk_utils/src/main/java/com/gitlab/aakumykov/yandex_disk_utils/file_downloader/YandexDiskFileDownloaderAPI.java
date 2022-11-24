package com.gitlab.aakumykov.yandex_disk_utils.file_downloader;

import com.yandex.disk.rest.json.Link;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

interface YandexDiskFileDownloaderAPI {

    @GET("public/resources/download")
    Call<Link> getPublicResourceDownloadLink(@Query("public_key") String publicKey,
                                             @Query("path") String path);

}
