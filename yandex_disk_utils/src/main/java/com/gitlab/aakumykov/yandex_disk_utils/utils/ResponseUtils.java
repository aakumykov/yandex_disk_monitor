package com.gitlab.aakumykov.yandex_disk_utils.utils;

public class ResponseUtils {

    public static <T> String codeAndMessage(retrofit2.Response<T> response) {
        String errorMsg = response.code() + ": " + response.message();
//        if (null != response.errorBody())
//            errorMsg += ", " + response.errorBody();
        return errorMsg;
    }

    public static String codeAndMessage(okhttp3.Response response) {
        String errorMsg = response.code() + ": " + response.message();
//        if (null != response.body())
//            errorMsg += ", " + response.body();
        return errorMsg;
    }
}
