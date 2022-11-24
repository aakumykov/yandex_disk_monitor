package com.gitlab.aakumykov.yandex_disk_utils.file_uploader;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;
import com.yandex.disk.rest.json.Link;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class YandexDiskFileUploader {

    private static final String DEFAULT_MIME_TYPE = "application/octet-stream";
    private static final String BASE_URL = "https://cloud-api.yandex.net";
    private static final String DS = "/";
    private final String mMimeType;


    // Конструкторы
    public YandexDiskFileUploader() {
        this(DEFAULT_MIME_TYPE);
    }

    public YandexDiskFileUploader(String mimeType) {
        mMimeType = mimeType;
    }


    // Главные методы
    public void uploadFile(@NonNull final String authToken,
                           @NonNull final File sourceFile,
                           @NonNull final String remoteFileName,
                           @NonNull final String remoteDirName,
                           final boolean overwriteIfExists,
                           final @Nullable Callbacks callbacks)
    {
        try {
            uploadFile(authToken, sourceFile, remoteFileName, remoteDirName, overwriteIfExists);

            if (null != callbacks)
                callbacks.onFileUploadingSuccess();
        }
        catch (IOException | BadResponseException e) {
            if (null != callbacks)
                callbacks.onFileUploadingError(e);
        }
    }


    public void uploadFile(@NonNull final String authToken,
                           @NonNull final File sourceFile,
                           @NonNull final String remoteDirName,
                           @NonNull final String remoteFileName,
                           final boolean overwriteIfExists)
            throws IOException, BadResponseException
    {
        checkNotNull(sourceFile);

        makeRemoteDir(authToken, "", remoteDirName, true);

        final String remoteFilePath = remoteDirName + DS + remoteFileName;

        final String uploadingURL = getFileUploadingURL(authToken, remoteFilePath, overwriteIfExists);

        final MediaType mediaType = MediaType.parse(mMimeType);

        final Request request = new Request.Builder()
                .url(uploadingURL)
                .put(RequestBody.create(mediaType, sourceFile))
                .build();

        executeOkhttpRequest(request);
    }



    // Внутренние методы
    @NonNull
    private String getFileUploadingURL(@NonNull final String authToken,
                                       @NonNull final String targetFilePath,
                                       final boolean overwriteIfExists)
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


    public void mkdir(@NonNull final String authToken,
                      @NonNull final String dirName,
                      final boolean ignoreIfDirExists)
            throws IOException, BadResponseException
    {
        makeDirTree(authToken, new String[]{}, dirName.split(DS), ignoreIfDirExists);
    }


    private void makeDirTree(final String authToken,
                             final String[] pathToDirChain,
                             final String[] creatingDirChain,
                             final boolean ignoreIfDirExists)
            throws IOException, BadResponseException
    {
        if (0 == creatingDirChain.length)
            return;

        final String path = String.join(DS, pathToDirChain);
        final String creatingDirName = creatingDirChain[0];

        makeRemoteDir(authToken, path, creatingDirName, ignoreIfDirExists);

        // Добавляю к цепочке созданных каталогов новый.
        final String[] createdDirsChain = Arrays.copyOf(pathToDirChain, pathToDirChain.length+1);
        createdDirsChain[pathToDirChain.length] = creatingDirName;

        // Укорачиваю цепочку каталогов, требующих созданния.
        final String[] remainingDirsChain = Arrays.copyOfRange(creatingDirChain, 1, creatingDirChain.length);

        makeDirTree(authToken, createdDirsChain, remainingDirsChain, ignoreIfDirExists);
    }


    private void makeRemoteDir(@NonNull final String authToken,
                               @NonNull final String path,
                               @NonNull final String dirName,
                               boolean ignoreIfDirExists)
            throws IOException, BadResponseException
    {
        checkNotNull(authToken);
        checkNotNull(path);
        checkNotNull(dirName);

        final String fullDirName = path + DS + dirName;

        final Response<Link> response = yandexDiskUploadingAPI().makeDir(authToken, fullDirName).execute();

        if (!response.isSuccessful()) {

            // Игнорирую если нужно, ошибку "уже существует" (код 409).
            final int code = response.code();
            if (ignoreIfDirExists && 409 == code)
                return;

            String errorMsg = code + ": " + response.message();
            ResponseBody errorBody = response.errorBody();
            if (null != errorBody)
                errorMsg += ", " + errorBody.string();
            throw new BadResponseException(errorMsg);
        }
    }



    private void executeOkhttpRequest(@NonNull Request request) throws IOException {

        checkNotNull(request);

        final OkHttpClient client = new OkHttpClient();

        try (okhttp3.Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful())
                throw new IOException(response.code()+": "+response.message());
        }
    }

    private YandexDiskFileUploaderAPI yandexDiskUploadingAPI() {
        return retrofit().create(YandexDiskFileUploaderAPI.class);
    }

    private Retrofit retrofit() {
        return new Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl(BASE_URL)
                .build();
    }


    public interface Callbacks {
        void onFileUploadingSuccess();
        void onFileUploadingError(Throwable t);
    }
}
