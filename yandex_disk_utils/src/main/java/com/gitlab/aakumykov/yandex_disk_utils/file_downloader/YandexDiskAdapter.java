package com.gitlab.aakumykov.yandex_disk_utils.file_downloader;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public abstract class YandexDiskAdapter {

    protected final static String API_BASE_URL = "https://cloud-api.yandex.net/v1/disk/";
    private final static Map<String,String> DEFAULT_HEADERS = new HashMap<String,String>(){
        {
            put("Content-Type", "application/json");
        }
    };

    protected Retrofit retrofit() {
        return new Retrofit.Builder()
                .baseUrl(API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(okHttpClient())
                .build();
    }

    private OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .addInterceptor(interceptor())
                .build();
    }

    private Interceptor interceptor() {
        return chain -> {
            final Request.Builder requestBuilder = chain.request().newBuilder();
            for (String headerName : DEFAULT_HEADERS.keySet())
                    requestBuilder.addHeader(headerName, Objects.requireNonNull(DEFAULT_HEADERS.get(headerName)));
            return chain.proceed(requestBuilder.build());
        };
    }
}
