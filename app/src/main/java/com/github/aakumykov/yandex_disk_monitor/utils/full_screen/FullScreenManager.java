package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class FullScreenManager implements View.OnApplyWindowInsetsListener {

    //
    // Log tag.
    //
    private static final String TAG = FullScreenManager.class.getSimpleName();

    //
    // Хранилище экзампляра класса Singleton-а.
    //
    private static FullScreenManager sOurInstance;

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
    // Окно Activity-пользователя этого класса.
    //
    private final Window mWindow;


    private final MutableLiveData<ScreenParams> mScreenParamsMutableLiveData =
            new MutableLiveData<>();


    private boolean mIsFullScreen = false;



    public static FullScreenManager getInstance(@NonNull FragmentActivity fragmentActivity) {
        if (null == sOurInstance)
            sOurInstance = new FullScreenManager(fragmentActivity);
        return sOurInstance;
    }


    /**
     * Конструктор.
     * @param fragmentActivity Пусть вас не смущает FragmentActivity: это предок
     *                         AppCompatActivity. Нужен именно этот класс, потому
     *                         что его возвращает метод {@link androidx.fragment.app.Fragment#requireActivity()} во фрагменте.
     */
    private FullScreenManager(@NonNull FragmentActivity fragmentActivity) {
        mWindow = fragmentActivity.getWindow();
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

        /* Здесь нужно использовать setValue(), при использовании postValue()
           панель инструментов дёргается при смене фрагмента. Вероятно, это происходит
           из-за задержки, так как postValue() выполняется асинхронно, с задержкой.*/
        mScreenParamsMutableLiveData.setValue(new ScreenParams(
                mIsFittedSystemBars,
                insets,
                statusBarVisible,
                navBarVisible
        ));

        // FIXME: а как же панель навигации?
        mIsFullScreen = !statusBarVisible;

        return v.onApplyWindowInsets(windowInsets);
    }


    public void toggleFitSystemBars() {
        if (mIsFittedSystemBars)
            unfitFromSystemBars();
        else
            fitToSystemBars();
    }


    /**
     * Расширяет окно так, что оно "заходит" под системные панели.
     */
    public void unfitFromSystemBars() {
        if (insetsControllerNotReady()) return;
        WindowCompat.setDecorFitsSystemWindows(mWindow, false);
        mIsFittedSystemBars = false;
    }


    /**
     * Вписывает окно в системные панели.
     */
    public void fitToSystemBars() {
        if (insetsControllerNotReady()) return;
        WindowCompat.setDecorFitsSystemWindows(mWindow, true);
        mIsFittedSystemBars = true;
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


    public LiveData<ScreenParams> getScreenParams() {
        return mScreenParamsMutableLiveData;
    }


    public void toggleFullScreen() {
        if (mIsFullScreen)
            exitFullScreen();
        else
            enterFullScreen();
    }

    public void enterFullScreen() {
        if (null != mWindowInsetsControllerCompat)
            mWindowInsetsControllerCompat.hide(systemBarsMask());
    }

    public void exitFullScreen() {
        if (null != mWindowInsetsControllerCompat)
            mWindowInsetsControllerCompat.show(systemBarsMask());
    }

    public boolean isFullScreen() {
        return mIsFullScreen;
    }
}
