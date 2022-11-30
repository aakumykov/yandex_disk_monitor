package com.gitlab.aakumykov.yandex_disk_utils.file_downloader;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.gitlab.aakumykov.rx_file_downloader.RxFileDownloader;
import com.gitlab.aakumykov.yandex_disk_utils.RetrofitHolderForYandexDisk;
import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;
import com.gitlab.aakumykov.yandex_disk_utils.exceptions.NullBodyException;
import com.gitlab.aakumykov.yandex_disk_utils.utils.ResponseUtils;
import com.yandex.disk.rest.json.Link;

import java.io.File;
import java.io.IOException;

import retrofit2.Response;

public class YandexDiskFileDownloader extends RetrofitHolderForYandexDisk {

    public File downloadFile(@NonNull String resourceKey, @NonNull String filePath, @NonNull File targetFile)
            throws IOException, BadResponseException {
        checkNotNull(resourceKey);
        checkNotNull(filePath);
        checkNotNull(targetFile);

        String downloadLink = getDownloadLink(resourceKey, filePath);

        return loadFileFromURL(downloadLink, targetFile);
    }


    public String getDownloadLink(String resourceKey, String filePath)
            throws IOException, BadResponseException {
        Response<Link> response = retrofit().create(YandexDiskFileDownloaderAPI.class)
                .getPublicResourceDownloadLink(resourceKey, filePath).execute();

        if (!response.isSuccessful())
            throw new BadResponseException(ResponseUtils.codeAndMessage(response));

        Link link = response.body();
        if (null == link)
            throw new NullBodyException();

        return link.getHref();
    }


    // TODO: убрать зависимость от RxFileDownloader
    private File loadFileFromURL(String downloadLink, File targetFile) throws IOException, BadResponseException {
        return RxFileDownloader.createDefault().loadFile(downloadLink, targetFile).blockingGet();
    }


    public interface Callbacks {
        void onYandexDiskFileDownloadSuccess(@NonNull File file);
        void onYandexDiskFileDownloadFailed(@NonNull Exception e);
    }
}
