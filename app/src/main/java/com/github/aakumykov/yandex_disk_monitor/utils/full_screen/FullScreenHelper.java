package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import android.util.Log;
import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class FullScreenHelper {

    private static final String TAG = FullScreenHelper.class.getSimpleName();
    private static final int sDefaultSystemBarsBehaviour = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE;
    @NonNull private final Callback mCallback;
    @Nullable private final WindowInsetsControllerCompat mWindowInsetsControllerCompat;
    private boolean mIsFullScreen = false;


    public FullScreenHelper(@NonNull AppCompatActivity activity,
                            @NonNull FullScreenHelper.Callback callback) {
        mCallback = callback;

        final Window window = activity.getWindow();
        final View decorView = window.getDecorView();

        decorView.setOnApplyWindowInsetsListener((v, windowInsets) -> {
            final WindowInsetsCompat windowInsetsCompat = WindowInsetsCompat.toWindowInsetsCompat(windowInsets);
            final Insets insets = windowInsetsCompat.getInsets(systemBarsMask());
            if (mIsFullScreen)
                mCallback.onEnterFullScreen(insets);
            else
                mCallback.onExitFullScreen(insets);
            return v.onApplyWindowInsets(windowInsets);
        });

        WindowCompat.setDecorFitsSystemWindows(window, false);
        // TODO: applyFitsSystemWindow()

        mWindowInsetsControllerCompat = WindowCompat.getInsetsController(window, decorView);
        applySystemBarsBehaviour();
    }


    public void enterFullScreen() {
        if (null == mWindowInsetsControllerCompat) {
            insetsControllerError();
            return; }

        if (!mIsFullScreen) {
            mWindowInsetsControllerCompat.hide(systemBarsMask());
            mIsFullScreen = true;
        }
    }


    public void exitFullScreen() {
        if (null == mWindowInsetsControllerCompat) {
            Log.e(TAG, "WindowInsetsCompat is null");
            return; }

        if (mIsFullScreen) {
            mWindowInsetsControllerCompat.show(systemBarsMask());
            mIsFullScreen = false;
        }
    }


    public void toggleFullscreen() {
        if (mIsFullScreen)
            exitFullScreen();
        else
            enterFullScreen();
    }


    public boolean isFullscreen() {
        return mIsFullScreen;
    }


    // TODO: задавать, какие панели скрывать
    private int systemBarsMask() {
        return WindowInsetsCompat.Type.systemBars();
    }

    private void insetsControllerError() {
        Log.e(TAG, "WindowInsetsCompat is null");
    }

    private void applySystemBarsBehaviour() {
        if (null != mWindowInsetsControllerCompat)
            mWindowInsetsControllerCompat.setSystemBarsBehavior(sDefaultSystemBarsBehaviour);
    }


    public interface Callback {
        void onEnterFullScreen(Insets insets);
        void onExitFullScreen(Insets insets);
    }
}
