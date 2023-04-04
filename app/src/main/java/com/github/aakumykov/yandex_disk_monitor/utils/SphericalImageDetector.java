package com.github.aakumykov.yandex_disk_monitor.utils;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.exifinterface.media.ExifInterface;

import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.io.IOException;

// FIXME: жёсткая проверка аргументов!
public class SphericalImageDetector {

    private static final String TAG = SphericalImageDetector.class.getSimpleName();
    private static final int WRONG_INTEGER = -1;


    public static boolean isSphericalImage(@NonNull File imageFile) {
        return has2x1dimensions(imageFile) && widthIsOrMore(imageFile,5000);
    }


    private static boolean has2x1dimensions(File imageFile) {
        return 2f == 1f * getExifWidth(imageFile) / getExifHeight(imageFile);
    }

    private static boolean widthIsOrMore(@NonNull File imageFile, final int widthThreshold) {
        return getExifWidth(imageFile) >= widthThreshold;
    }

    private static int getExifWidth(File imageFile) throws NumberFormatException {
        return integerFromExif(imageFile, ExifInterface.TAG_PIXEL_X_DIMENSION);
    }

    private static int getExifHeight(File imageFile) throws NumberFormatException {
        return integerFromExif(imageFile, ExifInterface.TAG_PIXEL_Y_DIMENSION);
    }

    private static int integerFromExif(@NonNull File imageFile, @NonNull String exifTag) {
        try {
            return Integer.parseInt(getExifValue(imageFile, exifTag));
        }
        catch (NumberFormatException e) {
            Log.w(TAG, ExceptionUtils.getErrorMessage(e), e);
            return WRONG_INTEGER;
        }
    }

    @Nullable
    private static String getExifValue(@NonNull File imageFile, String exifTag) {
        try {
            final ExifInterface exifInterface = new ExifInterface(imageFile);
            return exifInterface.getAttribute(exifTag);
        }
        catch (IOException e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            return null;
        }
    }
}
