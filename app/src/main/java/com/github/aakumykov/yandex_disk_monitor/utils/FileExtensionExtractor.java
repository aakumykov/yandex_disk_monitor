package com.github.aakumykov.yandex_disk_monitor.utils;

import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Выделяет расширение файла из его имени.
 */
public class FileExtensionExtractor {

    private final static String PATTERN_STRING = "^(.+)[.]\\s*([^.\\s]+)\\s*$";
    private static final int PATTERN_FLAGS = Pattern.CASE_INSENSITIVE | Pattern.MULTILINE;

    @Nullable
    public static String getFileExtension(final String testedFileName) {

        if (null == testedFileName)
            return null;

        final String fileName = testedFileName.trim();
        if ("".equals(fileName))
            return null;


        final Matcher matcher = Pattern.compile(PATTERN_STRING, PATTERN_FLAGS).matcher(fileName);

        if (matcher.matches() && 2 == matcher.groupCount()) {

            String fileExtension = matcher.group(2);

            if (null == fileExtension)
                return null;

            fileExtension = fileExtension.trim();

            if ("".equals(fileExtension))
                return null;

            return fileExtension;
        }

        return null;
    }
}
