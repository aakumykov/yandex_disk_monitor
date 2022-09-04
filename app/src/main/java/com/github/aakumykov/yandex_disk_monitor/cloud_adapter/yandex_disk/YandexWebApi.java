package com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk;

import com.yandex.disk.rest.json.Link;
import com.yandex.disk.rest.json.Resource;

import io.reactivex.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface YandexWebApi {

    @GET("public/resources")
    Single<Resource> getPublicResourceInfo(@Query("public_key") String publicKey);

    @GET("public/resources")
    Single<Resource> getPublicResourceInfo(@Query("public_key") String publicKey, @Query("path") String path);


    @GET("public/resources/download")
    Single<Link> getPublicResourceDownloadLink(@Query("public_key") String publicKey);

    @GET("public/resources/download")
    Single<Link> getPublicResourceDownloadLink(@Query("public_key") String publicKey, @Query("path") String path);

}
