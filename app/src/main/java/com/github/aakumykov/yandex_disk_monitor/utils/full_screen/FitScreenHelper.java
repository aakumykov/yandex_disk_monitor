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

public class FitScreenHelper {

    //
    // Log tag.
    //
    private static final String TAG = FitScreenHelper.class.getSimpleName();

    private static final int DEFAULT_SYSTEM_BARS_BEHAVIOUR =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE;

    //
    // Controller to change Window insets and hide toolbars.
    //
    @Nullable private final WindowInsetsControllerCompat mWindowInsetsControllerCompat;

    //
    // Flag to track fullscreen state. Needed because WindowInsetsController cannot be used to determine
    // this state dynamically.
    //
    private boolean mIsFittedSystemBars = false;

    private boolean mIsFullScreen = false;

    private boolean mIsFirstRun = true;

    //
    // Window of the activity that uses this class.
    //
    private final Window mWindow;

    //
    // Callbacks to be executed on fitting state changes.
    //
    @Nullable private FullScreenHelperCallback mCallback;


    public FitScreenHelper(@NonNull AppCompatActivity activity) {

        mWindow = activity.getWindow();
        final View decorView = mWindow.getDecorView();

        mWindowInsetsControllerCompat = WindowCompat.getInsetsController(mWindow, decorView);
        mWindowInsetsControllerCompat.setSystemBarsBehavior(DEFAULT_SYSTEM_BARS_BEHAVIOUR);

        decorView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @NonNull @Override
            public WindowInsets onApplyWindowInsets(@NonNull View v, @NonNull WindowInsets windowInsets) {

                final WindowInsetsCompat windowInsetsCompat = WindowInsetsCompat.toWindowInsetsCompat(windowInsets);
                final Insets insets = windowInsetsCompat.getInsets(systemBarsMask());

                if (null != mCallback)
                    mCallback.onFitDeviceScreenChanged(insets, mIsFittedSystemBars);

                return v.onApplyWindowInsets(windowInsets);
            }
        });

        decorView.setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() {
            @Override
            public void onSystemUiVisibilityChange(int visibility) {
                if (mIsFirstRun) {
                    mIsFirstRun = false;
                    return; }

                if (null != mCallback)
                    mCallback.onIsFullScreenChanged(mIsFullScreen);
            }
        });
    }


    public void setCallback(@NonNull FullScreenHelperCallback callback) {
        mCallback = callback;
    }

    public void unsetCallbacks() {
        mCallback = null;
    }


    public void unfitFromSystemBars() {
        if (insetsControllerNotReady()) return;
        WindowCompat.setDecorFitsSystemWindows(mWindow, false);
        mIsFittedSystemBars = false;
    }

    public void fitToSystemBars() {
        if (insetsControllerNotReady()) return;
        WindowCompat.setDecorFitsSystemWindows(mWindow, true);
        mIsFittedSystemBars = true;
    }


    public void enterFullScreen() {
        if (insetsControllerNotReady()) return;
        mWindowInsetsControllerCompat.hide(systemBarsMask());
        mIsFullScreen = true;
    }

    public void exitFullScreen() {
        if (insetsControllerNotReady()) return;
        mWindowInsetsControllerCompat.show(systemBarsMask());
        mIsFullScreen = false;
    }

    public void toggleFullScreen() {
        if (mIsFullScreen)
            exitFullScreen();
        else
            enterFullScreen();
    }

    public boolean isFullScreen() {
        return mIsFullScreen;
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

    public void toggleFitSystemBars() {
        if (mIsFittedSystemBars)
            unfitFromSystemBars();
        else
            fitToSystemBars();
    }

    public interface FullScreenHelperCallback {
        void onFitDeviceScreenChanged(Insets insets, boolean isFitted);
        void onIsFullScreenChanged(boolean isFullScreen);
    }
}
