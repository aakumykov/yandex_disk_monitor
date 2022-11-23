package com.gitlab.aakumykov.yandex_disk_file_uploader;

import com.yandex.disk.rest.json.Link;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface YandexDiskFileUploadingAPI {

    @GET("/v1/disk/resources/upload")
    @Headers({"Content-Type: application/json"})
    Call<Link> getLinkForFileUploading(@Header("Authorization") String authToken,
                                       @Query("path") String targetFilePath,
                                       @Query("overwrite") boolean overwriteIfExists);

    @PUT("/v1/disk/resources")
    Call<Link> makeDir(@Header("Authorization") String authToken,
                       @Query("path") String targetDirName);
}
