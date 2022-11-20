package com.gitlab.aakumykov.yandex_disk_file_uploader;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yandex.disk.rest.json.Link;

import java.io.File;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class YandexDiskFileUploader {

    private static final String DIRECTORY_SEPARATOR = "/";
    private static final String DEFAULT_MIME_TYPE = "application/octet-stream";
    private static final String BASE_URL = "https://cloud-api.yandex.net";
    private final String mMimeType;

    public YandexDiskFileUploader() {
        this(DEFAULT_MIME_TYPE);
    }

    public YandexDiskFileUploader(String mimeType) {
        mMimeType = mimeType;
    }


    public void uploadFile(@NonNull String authToken,
                           @NonNull File sourceFile,
                           @NonNull String remoteFileName,
                           @Nullable String remoteDirName,
                           boolean overwriteIfExists,
                           @Nullable Callbacks callbacks)
    {
        checkNotNull(sourceFile);
        // Другие объектные аргументы проверяются на null в функции "getFileUploadingURL"

        try {
            String targetFilePath = (null != remoteDirName) ?
                    remoteDirName + DIRECTORY_SEPARATOR + remoteFileName :
                    remoteFileName;

            final String uploadingURL = getFileUploadingURL(authToken, targetFilePath, overwriteIfExists);

            final MediaType mediaType = MediaType.parse(mMimeType);

            final Request request = new Request.Builder()
                    .url(uploadingURL)
                    .put(RequestBody.create(mediaType, sourceFile))
                    .build();

            executeOkhttpRequest(request);

            if (null != callbacks)
                callbacks.onFileUploadingSuccess();
        }
        catch (IOException | BadResponseException e) {
            if (null != callbacks)
                callbacks.onFileUploadingError(e);
        }
    }

    public void uploadFile(@NonNull String authToken,
                           @NonNull File sourceFile,
                           @NonNull String remoteFileName,
                           @Nullable String remoteDirName,
                           boolean overwriteIfExists)
    {
        uploadFile(authToken, sourceFile, remoteFileName, remoteDirName, overwriteIfExists, null);
    }

    @NonNull
    private String getFileUploadingURL(@NonNull String authToken,
                                       @NonNull String targetFilePath,
                                       boolean overwriteIfExists)
            throws IOException, BadResponseException
    {
        checkNotNull(authToken);
        checkNotNull(targetFilePath);

        final Response<Link> response = yandexDiskUploadingAPI().getLinkForFileUploading(
                authToken,
                targetFilePath,
                overwriteIfExists
        ).execute();

        if (!response.isSuccessful()) {
            String errorMsg = response.code()+": "+response.message();
            final ResponseBody errorBody = response.errorBody();
            if (null != errorBody)
                errorMsg += ", "+errorBody.string();
            throw new BadResponseException(errorMsg);
        }

        final Link link = response.body();
        if (null == link)
            throw new BadResponseException("Тело ответа == null");

        final String href = link.getHref();
        if (null == href)
            throw new BadResponseException("Href from Link == null");

        return href;
    }

    private void executeOkhttpRequest(@NonNull Request request) throws IOException {

        checkNotNull(request);

        final OkHttpClient client = new OkHttpClient();

        try (okhttp3.Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful())
                throw new IOException(codeAndMessage(response));
        }
    }

    private YandexDiskFileUploadingAPI yandexDiskUploadingAPI() {
        return retrofit().create(YandexDiskFileUploadingAPI.class);
    }

    private Retrofit retrofit() {
        return new Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl(BASE_URL)
                .build();
    }

    private String codeAndMessage(okhttp3.Response response) {
        return response.code() + ": " + response.message();
    }



    public interface Callbacks {
        void onFileUploadingSuccess();
        void onFileUploadingError(Throwable t);
    }
}
