package a.b.okhttp_file_downloader.exceptions;

import okhttp3.Response;

public class BadResponseException extends Exception {

    public BadResponseException(Response response, String requestUrl) {
        super(response.code()+": "+response.message()+"; request URL: "+requestUrl);
    }
}
