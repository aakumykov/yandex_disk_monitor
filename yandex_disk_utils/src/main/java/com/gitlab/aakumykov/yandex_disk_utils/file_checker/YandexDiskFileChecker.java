package com.gitlab.aakumykov.yandex_disk_utils.file_checker;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.util.Log;

import androidx.annotation.NonNull;

import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;
import com.google.gson.Gson;
import com.yandex.disk.rest.json.Resource;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class YandexDiskFileChecker {

    private static final String BASE_URL = "https://cloud-api.yandex.net/v1/disk/";
    private static final String TAG = YandexDiskFileChecker.class.getSimpleName();

    public boolean fileExists(@NonNull String resourceKey,
                              @NonNull String filePath)
            throws IOException, BadResponseException
    {
        checkNotNull(resourceKey);
        checkNotNull(filePath);

        Response<Resource> response = yandexDiskFileInfoAPI().getPublicResourceInfo(resourceKey, filePath).execute();

        final int code = response.code();

        if (200 == code)
            return true;

        if (404 == code)
            return false;

        if (429 == code) {
            final ResponseBody errorBody = response.errorBody();
            String ebs = errorBody.string();
            YandexDiskError yandexDiskError = new Gson().fromJson(ebs, YandexDiskError.class);
            Log.d(TAG, yandexDiskError.toString());
        }

        String errorMsg = code + ":" + response.message();
        final ResponseBody errorBody = response.errorBody();
        if (null != errorBody)
            errorMsg += ", " + errorBody.string();

        throw new BadResponseException(errorMsg);
    }


    YandexDiskFileCheckerAPI yandexDiskFileInfoAPI() {
        return retrofit().create(YandexDiskFileCheckerAPI.class);
    }

    private Retrofit retrofit() {
        return new Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl(BASE_URL)
                .build();
    }
}
