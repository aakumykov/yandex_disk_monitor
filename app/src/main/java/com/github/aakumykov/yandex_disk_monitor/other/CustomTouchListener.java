package com.github.aakumykov.yandex_disk_monitor.other;

import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.view_holders.callbacks.ItemTouchCallback;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Класс слушает события прикосновения к View, взывая методы onTouchDown(), onTouchMove(), onTouchUp()
 * в соответствующие фазы взаимодействия с View. Выявляет условия возникновения событий Click и LongClick,
 * вызывая view.performClick() и view.performLongClick() соответственно (если эти слушатели установлены).
 *
 * Условие для Click - движение ("move") после события "down" не должно превышать порог
 * (по умолчанию 5 точек, меняется через конструктор).
 *
 * LongClick имеет те же ограничения, что и Click, и вызывается через промежуток времени,
 * определённый в системе (ViewConfiguration.getLongPressTimeout()).
 *
 * Имеет параметры конструктора, которые позволяют определить, вызывать ли событие UP после Click,
 * LongClick; вызывать ли MOVE после LongClick.
 *
 * Для предотврещения вызова LongClick при скролле списка, членами которого являются View,
 * использующие этот класс, необходимо вызывать метод {@link #onParentViewScrolling()}.
 */
public class CustomTouchListener implements View.OnTouchListener {

    private static final String TAG = CustomTouchListener.class.getSimpleName();


    public CustomTouchListener() {
        this(DEFAULT_MOVEMENT_THRESHOLD, DEFAULT_LONG_CLICK_TIMEOUT);
    }

    public CustomTouchListener(float movementThreshold, long longClickTimeout) {
        this(movementThreshold,
                longClickTimeout,
                false,
                false,
                false);
    }

    public CustomTouchListener(boolean riseUpEventAfterClick,
                               boolean riseUpEventAfterLongClick,
                               boolean riseMoveEventAfterLongClick) {
        this(DEFAULT_MOVEMENT_THRESHOLD,
                DEFAULT_LONG_CLICK_TIMEOUT,
                riseUpEventAfterClick,
                riseUpEventAfterLongClick,
                riseMoveEventAfterLongClick);
    }

    public CustomTouchListener(float movementThreshold,
                               long longClickTimeout,
                               boolean riseUpEventAfterClick,
                               boolean riseUpEventAfterLongClick,
                               boolean riseMoveEventAfterLongClick) {
        mMovementThreshold = movementThreshold;
        mLongClickTimeout = longClickTimeout;
        mRiseUpEventAfterClick = riseUpEventAfterClick;
        mRiseUpEventAfterLongClick = riseUpEventAfterLongClick;
        mRiseMoveEventAfterLongClick = riseMoveEventAfterLongClick;
    }


    private static final long DEFAULT_LONG_CLICK_TIMEOUT = ViewConfiguration.getLongPressTimeout();
    private static final float DEFAULT_MOVEMENT_THRESHOLD = 5f;

    private final boolean mRiseUpEventAfterClick;
    private final boolean mRiseUpEventAfterLongClick;
    private final boolean mRiseMoveEventAfterLongClick;

    private float mMovementThreshold;
    private long mLongClickTimeout;

    // Эти поля нужно сбрасывать в значения по умолчанию в методе resetState().
    private float mTouchX1 = 0F;
    private float mTouchY1 = 0F;
    private boolean mIsMoved = false;
    private boolean mIsUpped = false;
    private final AtomicBoolean mIsLongClickOccurred = new AtomicBoolean(false);
    private final AtomicBoolean mParentWasScrolled = new AtomicBoolean(false);
    @Nullable private ItemTouchCallback mItemTouchCallback;

    // Лист регистрации Runnable, которые навешиваются на View для отсчёта времени до длинного
    // щелчка. Удаляются из своих View при скролле [родительского для них] RecyclerView.
    private final ConcurrentHashMap<Runnable,View> mLongClickWaitersRegistry = new ConcurrentHashMap<>();

    public CustomTouchListener(boolean riseUpEventAfterClick,
                               boolean riseUpEventAfterLongClick,
                               boolean riseMoveEventAfterLongClick,
                               @NonNull ItemTouchCallback itemTouchCallback) {
        this(riseUpEventAfterClick, riseUpEventAfterLongClick, riseMoveEventAfterLongClick);
        mItemTouchCallback = itemTouchCallback;
    }


    public void onTouchDown() {
        if (null != mItemTouchCallback)
            mItemTouchCallback.onItemTouchedDown(null);
    }

    public void onTouchMove() {

    }

    public void onTouchUp() {

    }

    /**
     * Устанавливает флаг, означающий, что View был прокручен внутри родительского View, а значит,
     * цикл событий прикосновения touch down-[move]-up нарушен.
     * Останавливает отсчёт времени до длинного щелчка (событие LongClick), которое начинается
     * в фазе "touched down".
     */
    public void onParentViewScrolling() {
        Log.d(TAG, "onParentViewScrolling()");
        mParentWasScrolled.set(true);
        resetLongClickWaiters();
    }


    // TODO: попробовать заменить расширение на делегирование...
    @Override
    public boolean onTouch(View v, MotionEvent event) {

        switch (event.getAction()) {

            case (MotionEvent.ACTION_DOWN):
                resetState();
                rememberInitialXY(event);
                onTouchDown();
                waitForLongClick(v);
                return true;

            case (MotionEvent.ACTION_MOVE):
                if (moveThresholdExceeded(event)) {
                    if (!mIsLongClickOccurred.get()) {
                        mIsMoved = true;
                        onTouchMove();
                    }
                    else {
                        if (mRiseMoveEventAfterLongClick) {
                            mIsMoved = true;
                            onTouchMove();
                        }
                    }
                }
                return true;

            case (MotionEvent.ACTION_UP):
//                Log.d(TAG, "MotionEvent.ACTION_UP");

                mIsUpped = true;

                if (mIsLongClickOccurred.get()) {
                    if (mRiseUpEventAfterLongClick)
                        onTouchUp();
                }
                else {
                    if (!moveThresholdExceeded(event) && v.hasOnClickListeners()) {
                        v.performClick();
                        if (mRiseUpEventAfterClick)
                            onTouchUp();
                    }
                    else
                        onTouchUp();
                }

                return true;

            case (MotionEvent.ACTION_CANCEL):
            case (MotionEvent.ACTION_OUTSIDE):
                return true;

            default:
                return v.onTouchEvent(event);
        }
    }


    private void resetLongClickWaiters() {
        for (Runnable runnable : mLongClickWaitersRegistry.keySet()) {
            View view = mLongClickWaitersRegistry.get(runnable);
            if (null != view)
                view.removeCallbacks(runnable);
        }
    }

    private void rememberInitialXY(MotionEvent event) {
        mTouchX1 = event.getX();
        mTouchY1 = event.getY();
    }

    private void waitForLongClick(View view) {

        if (!view.isLongClickable())
            return;

        final Runnable runnable = () -> {
            if (!mIsMoved && !mIsUpped) {
                view.performLongClick();
                mIsLongClickOccurred.set(true);
                removeRunnableFromRegistry(view);
            }
        };

        mLongClickWaitersRegistry.put(runnable, view);

        view.postDelayed(runnable, mLongClickTimeout);
    }

    private void removeRunnableFromRegistry(View view) {
        for (Runnable key : mLongClickWaitersRegistry.keySet()) {
            View value = mLongClickWaitersRegistry.get(key);
            if (view.equals(value))
                mLongClickWaitersRegistry.remove(key);
        }
    }

    private boolean moveThresholdExceeded(MotionEvent motionEvent) {
        final float deltaX = Math.abs(motionEvent.getX() - mTouchX1);
        final float deltaY = Math.abs(motionEvent.getY() - mTouchY1);
        return (deltaX > mMovementThreshold || deltaY > mMovementThreshold);
    }

    private void resetState() {
        mTouchX1 = 0f;
        mTouchY1 = 0f;
        mIsMoved = false;
        mIsUpped = false;
        mIsLongClickOccurred.set(false);
        mParentWasScrolled.set(false);
    }

    @Deprecated
    public void setLongClickTimeout(int timeoutMs) {
        mLongClickTimeout = timeoutMs;
    }

    @Deprecated
    public void setMovementThreshold(float aFloat) {
        mMovementThreshold = aFloat;
    }
}
