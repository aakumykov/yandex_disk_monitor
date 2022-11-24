package com.gitlab.aakumykov.yandex_disk_utils.file_checker;

import androidx.annotation.Nullable;

import com.yandex.disk.rest.json.Resource;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

interface YandexDiskFileCheckerAPI {

    @GET("public/resources")
    Call<Resource> getPublicResourceInfo(@Query("public_key") String publicKey,
                                         @Query("path") @Nullable String path);
}
