package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import android.util.Log;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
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


    public FullScreenHelper2(@NonNull AppCompatActivity activity) {
        mWindow = activity.getWindow();
        mWindowInsetsControllerCompat = WindowCompat.getInsetsController(mWindow, mWindow.getDecorView());
    }


    public void expandActivityToDeviceScreen(boolean alsoHideToolbars) {
        if (insetsControllerNotReady()) return;
        /*if (!mIsFullScreen) {
            mWindowInsetsControllerCompat.hide(systemBarsMask());
            mIsFullScreen = true;
        }*/
        WindowCompat.setDecorFitsSystemWindows(mWindow, false);
        mIsFittedDeviceScreen = true;
    }

    public void collapseActivityFromDeviceScreen(boolean alsoShowToolbars) {
        if (insetsControllerNotReady()) return;
        WindowCompat.setDecorFitsSystemWindows(mWindow, false);
        mIsFittedDeviceScreen = true;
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



}
