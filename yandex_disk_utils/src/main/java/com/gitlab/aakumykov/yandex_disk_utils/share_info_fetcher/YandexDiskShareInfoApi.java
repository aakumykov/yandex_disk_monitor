package com.gitlab.aakumykov.yandex_disk_utils.share_info_fetcher;

import com.yandex.disk.rest.json.Resource;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

interface YandexDiskShareInfoApi {

    @GET("public/resources")
    Call<Resource> getPublicResourceInfo(@Query("public_key") String publicKey);
}
