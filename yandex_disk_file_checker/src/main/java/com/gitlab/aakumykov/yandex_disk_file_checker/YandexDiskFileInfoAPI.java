package com.gitlab.aakumykov.yandex_disk_file_checker;

import androidx.annotation.Nullable;

import com.yandex.disk.rest.json.Resource;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

interface YandexDiskFileInfoAPI {

    @GET("public/resources")
    Call<Resource> getPublicResourceInfo(@Query("public_key") String publicKey,
                                         @Query("path") @Nullable String path);
}
