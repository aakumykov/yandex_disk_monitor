package com.github.aakumykov.yandex_disk_monitor.web_apis;

import com.yandex.disk.rest.json.Link;
import com.yandex.disk.rest.json.Resource;

import io.reactivex.Single;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface YandexDiskWebApi {

    @GET("public/resources")
    Single<Resource> getPublicResourceAsSingle(@Query("public_key") String publicKey,
                                               @Query("path") String path,
                                               @Query("sort") String sortByField,
                                               @Query("offset") int offset,
                                               @Query("limit") int limit);

    @GET("public/resources")
    Call<Resource> getPublicResource(@Query("public_key") String publicKey,
                                             @Query("path") String path,
                                             @Query("sort") String sortByField,
                                             @Query("offset") int offset,
                                             @Query("limit") int limit);

    @GET("public/resources/download")
    Single<Link> getPublicResourceDownloadLink(@Query("public_key") String publicKey, @Query("path") String path);

}
