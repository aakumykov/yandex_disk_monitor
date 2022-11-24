package com.gitlab.aakumykov.yandex_disk_utils;

import retrofit2.Response;

public class ResponseUtils {

    public static <T> String getError(Response<T> response) {
        String errorMsg = response.code() + ": " + response.message();
        if (null != response.errorBody())
            errorMsg += ", " + response.errorBody();
        return errorMsg;
    }
}
