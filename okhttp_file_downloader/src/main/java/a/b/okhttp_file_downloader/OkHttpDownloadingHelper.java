package a.b.okhttp_file_downloader;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.IOException;

import a.b.okhttp_file_downloader.exceptions.BadResponseException;
import a.b.okhttp_file_downloader.exceptions.EmptyBodyException;
import okhttp3.OkHttpClient;

public class OkHttpDownloadingHelper {

    private static final String TEMP_PREFIX = "temp_";
    private static final String TEMP_SUFFIX = "_temp";
    private final File mTempDir;

    public OkHttpDownloadingHelper(@NonNull File tempDir) {
        mTempDir = checkNotNull(tempDir);
    }

    public File downloadFile(String sourceURL)
            throws IOException, BadResponseException, EmptyBodyException
    {
        final File tempFile = File.createTempFile(TEMP_PREFIX, TEMP_SUFFIX, mTempDir);
        downloadFileTo(sourceURL, tempFile);
        return tempFile;
    }

    public void downloadFileTo(String sourceURL, File targetFile)
            throws IOException, BadResponseException, EmptyBodyException
    {
        final OkHttpClient okHttpClient = new OkHttpClient();
        final OkHttpFileWriter okHttpFileWriter = new OkHttpFileWriter(targetFile);

        new OkHttpFileDownloader(okHttpClient, okHttpFileWriter).download(sourceURL);
    }
}
