package a.b.okhttp_file_downloader.exceptions;

import okhttp3.Response;

public class EmptyBodyException extends BadResponseException {
    public EmptyBodyException(Response response) {
        super(response);
    }
}
