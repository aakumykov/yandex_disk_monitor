package com.gitlab.aakumykov.yandex_disk_utils.share_info_fetcher;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;
import com.gitlab.aakumykov.yandex_disk_utils.utils.ResponseUtils;
import com.yandex.disk.rest.json.Resource;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class YandexDiskShareInfoFetcher {

    public String getShareName(@NonNull String resourceKey) throws IOException, BadResponseException {

        checkNotNull(resourceKey);

        final Response<Resource> response = getWebApi().getPublicResourceInfo(resourceKey).execute();
        if (!response.isSuccessful())
            throw new BadResponseException(ResponseUtils.codeAndMessage(response));

        final Resource resource = response.body();
        if (null == resource)
            throw new BadResponseException("Response body is null");

        return resource.getName();
    }

    public void getShareName(@NonNull String resourceKey, @NonNull Callbacks callbacks) {

        checkNotNull(resourceKey);
        checkNotNull(callbacks);

        try {
            String name = getShareName(resourceKey);
            callbacks.onYandexDiskShareNameFetchSuccess(name);
        }
        catch (IOException | BadResponseException e) {
            callbacks.onYandexDiskShareNameFetchError(e);
        }
    }


    private YandexDiskShareInfoApi getWebApi() {

        OkHttpClient.Builder okHttpClientBuilder = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request request = chain.request().newBuilder()
                            .addHeader("Content-Type", "application/json")
                            .build();
                    return chain.proceed(request);
                });

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://cloud-api.yandex.net/v1/disk/")
                .addConverterFactory(GsonConverterFactory.create())
                .client(okHttpClientBuilder.build())
                .build();

        return retrofit.create(YandexDiskShareInfoApi.class);
    }


    public interface Callbacks {
        void onYandexDiskShareNameFetchSuccess(@NonNull String name);
        void onYandexDiskShareNameFetchError(@NonNull Exception e);
    }
}
