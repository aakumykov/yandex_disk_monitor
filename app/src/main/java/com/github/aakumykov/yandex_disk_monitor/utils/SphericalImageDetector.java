package com.github.aakumykov.yandex_disk_monitor.utils;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.exifinterface.media.ExifInterface;

import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.io.IOException;

public class SphericalImageDetector {

    private static final String TAG = SphericalImageDetector.class.getSimpleName();
    private static final int WRONG_INTEGER = -1;
    private static final int IMAGE_WIDTH_THRESHOLD = 5000;


    public static boolean isSphericalImage(@NonNull File imageFile) {

        if (null == imageFile) {
            Log.e(TAG, "Image file argument is null. Cannot detect image is spherical, assume it not.");
            return false; }

        return has2x1dimensions(imageFile) && widthIsOrMore(imageFile, IMAGE_WIDTH_THRESHOLD);
    }


    private static boolean has2x1dimensions(@NonNull File imageFile) {
        return 2f == 1f * getExifWidth(imageFile) / getExifHeight(imageFile);
    }

    private static boolean widthIsOrMore(@NonNull File imageFile, final int widthThreshold) {
        return getExifWidth(imageFile) >= widthThreshold;
    }

    private static int getExifWidth(@NonNull File imageFile) throws NumberFormatException {
        return integerFromExif(imageFile, ExifInterface.TAG_PIXEL_X_DIMENSION);
    }

    private static int getExifHeight(@NonNull File imageFile) throws NumberFormatException {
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
    private static String getExifValue(@NonNull File imageFile, @NonNull String exifTag) {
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
