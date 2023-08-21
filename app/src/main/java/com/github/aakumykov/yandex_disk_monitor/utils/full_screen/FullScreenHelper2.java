package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class FullScreenHelper2 {

    //
    // Log tag.
    //
    private static final String TAG = FullScreenHelper2.class.getSimpleName();

    //
    // Controller to change Window insets and hide toolbars.
    //
    @Nullable private final WindowInsetsControllerCompat mWindowInsetsControllerCompat;

    //
    // Flag to track fullscreen state. Needed because WindowInsetsController cannot be used to determine
    // this state dynamically.
    //
    private boolean mIsFittedDeviceScreen = false;

    //
    // Window of the activity that uses this class.
    //
    private final Window mWindow;

    //
    // Callbacks to be executed on fitting state changes.
    //
    @Nullable private FullScreenHelperCallback mCallback;


    public FullScreenHelper2(@NonNull AppCompatActivity activity) {
        mWindow = activity.getWindow();
        final View decorView = mWindow.getDecorView();
        mWindowInsetsControllerCompat = WindowCompat.getInsetsController(mWindow, decorView);

        decorView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @NonNull @Override
            public WindowInsets onApplyWindowInsets(@NonNull View v, @NonNull WindowInsets windowInsets) {

                final WindowInsetsCompat windowInsetsCompat = WindowInsetsCompat.toWindowInsetsCompat(windowInsets);
                final Insets insets = windowInsetsCompat.getInsets(systemBarsMask());

                if (null != mCallback)
                    mCallback.onFitDeviceScreenChanged(insets, mIsFittedDeviceScreen);

                return v.onApplyWindowInsets(windowInsets);
            }
        });
    }


    public void fitActivityToDeviceScreen(boolean alsoHideToolbars) {
        if (insetsControllerNotReady()) return;
        /*if (!mIsFullScreen) {
            mWindowInsetsControllerCompat.hide(systemBarsMask());
            mIsFullScreen = true;
        }*/
        WindowCompat.setDecorFitsSystemWindows(mWindow, false);
        mIsFittedDeviceScreen = true;
    }

    public void unfitActivityFromDeviceScreen(boolean alsoShowToolbars) {
        if (insetsControllerNotReady()) return;
        WindowCompat.setDecorFitsSystemWindows(mWindow, true);
        mIsFittedDeviceScreen = false;
    }


    public void setCallback(@NonNull FullScreenHelperCallback callback) {
        mCallback = callback;
    }

    public void unsetCallbacks() {
        mCallback = null;
    }


    private int systemBarsMask() {
        return WindowInsetsCompat.Type.systemBars();
    }

    private boolean insetsControllerNotReady() {
        if (null == mWindowInsetsControllerCompat) {
            Log.e(TAG, "WindowInsetsCompat is null");
            return true; }
        return false;
    }


    public interface FullScreenHelperCallback {
        void onFitDeviceScreenChanged(Insets insets, boolean isFitted);
    }
}
