package a.b.okhttp_file_downloader.exceptions;

import okhttp3.Response;

public class BadResponseException extends Exception {
    public BadResponseException(Response response) {
        super(response.code()+": "+response.message());
    }
}
