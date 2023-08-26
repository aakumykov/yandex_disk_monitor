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

public class FitSystemBarsHelper implements View.OnApplyWindowInsetsListener {

    //
    // Log tag.
    //
    private static final String TAG = FitSystemBarsHelper.class.getSimpleName();

    //
    // Controller to change Window insets and hide toolbars.
    //
    @Nullable private final WindowInsetsControllerCompat mWindowInsetsControllerCompat;

    //
    // Флаг для отслеживания состояния списанности окна в системные панели.
    // Необходим потому, что метод onApplyWindowInsets() вызывается только один раз, что
    // не позволяет динамически определять состояние.
    // По умолчанию окно приложения вписано в системные панели.
    //
    private boolean mIsFittedSystemBars = true;


    //
    // Окно той Activity, которая пользуется этим классом.
    //
    private final Window mWindow;


    @Nullable
    private FitSystemBarsCallback mCallback;


    public FitSystemBarsHelper(@NonNull AppCompatActivity activity) {
        mWindow = activity.getWindow();
        final View decorView = mWindow.getDecorView();
        decorView.setOnApplyWindowInsetsListener(this);
        mWindowInsetsControllerCompat = WindowCompat.getInsetsController(mWindow, decorView);
    }


    @NonNull @Override
    public WindowInsets onApplyWindowInsets(@NonNull View v, @NonNull WindowInsets windowInsets) {

        final WindowInsetsCompat windowInsetsCompat = WindowInsetsCompat.toWindowInsetsCompat(windowInsets);

        final Insets insets = windowInsetsCompat.getInsets(systemBarsMask());
        final boolean statusBarVisible = windowInsetsCompat.isVisible(statusBarMask());
        final boolean navBarVisible = windowInsetsCompat.isVisible(navigationBarMask());

        if (null != mCallback)
            mCallback.onFullScreenStateChanged(
                    insets,
                    mIsFittedSystemBars,
                    statusBarVisible,
                    navBarVisible);

        return v.onApplyWindowInsets(windowInsets);
    }


    public void setCallback(@NonNull FitSystemBarsCallback callback) {
        mCallback = callback;
    }

    public void unsetCallbacks() {
        mCallback = null;
    }


    public void toggleFitSystemBars() {
        if (mIsFittedSystemBars)
            unfitFromSystemBars();
        else
            fitToSystemBars();
    }


    /**
     * Вписывает окно в системные панели.
     */
    public void fitToSystemBars() {
        if (insetsControllerNotReady()) return;
        WindowCompat.setDecorFitsSystemWindows(mWindow, true);
        mIsFittedSystemBars = true;
    }

    /**
     * Расширяет окно так, что оно "заходит" под системные панели.
     */
    public void unfitFromSystemBars() {
        if (insetsControllerNotReady()) return;
        WindowCompat.setDecorFitsSystemWindows(mWindow, false);
        mIsFittedSystemBars = false;
    }


    private int systemBarsMask() {
        return WindowInsetsCompat.Type.systemBars();
    }

    private int statusBarMask() {
        return WindowInsetsCompat.Type.statusBars();
    }

    private int navigationBarMask() {
        return WindowInsetsCompat.Type.navigationBars();
    }


    private boolean insetsControllerNotReady() {
        if (null == mWindowInsetsControllerCompat) {
            Log.e(TAG, "WindowInsetsCompat is null");
            return true; }
        return false;
    }



    public interface FitSystemBarsCallback {
        void onFullScreenStateChanged(Insets insets,
                                      boolean fitsSystemWindow,
                                      boolean statusBarVisible,
                                      boolean navigationBarVisible);
    }
}
