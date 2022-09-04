package com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.stuff;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class TempFileCreator {

    private static final String DEFAULT_TEMP_FILE_SUFFIX = "_tmp";
    private final String mTempFileSuffix;

    public TempFileCreator() {
        this(DEFAULT_TEMP_FILE_SUFFIX);
    }

    public TempFileCreator(String tempFileSuffix) {
        mTempFileSuffix = checkNotNull(tempFileSuffix);
    }


    public File createTempFile() throws IOException {
        return File.createTempFile(UUID.randomUUID().toString(), mTempFileSuffix);
    }
}
