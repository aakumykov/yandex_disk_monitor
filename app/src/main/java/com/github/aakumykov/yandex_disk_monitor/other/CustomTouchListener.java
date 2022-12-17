package com.github.aakumykov.yandex_disk_monitor.other;

import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Класс слушает события прикосновения к View, взывая методы onTouchDown(), onTouchMove(), onTouchUp()
 * в соответствующие фазы взаимодействия с View. Определяет события Click  и LongClick,
 * вызывая view.performClick() и view.performLongClick() соответственно.
 * Условие для Click - движение ("move") после события "down" не должно превышать порог
 * (по умолчанию 5 точек, меняется через конструктор). LongClick имеет те же ограничения, что Click
 * и вызывается через промежуток времени, определённый в системе
 * (и полученный методом ViewConfiguration.getLongPressTimeout()).
 */
public abstract class CustomTouchListener implements View.OnTouchListener {

    public CustomTouchListener() {
        mMovementThreshold = DEFAULT_MOVEMENT_THRESHOLD;
    }

    public CustomTouchListener(float movementThreshold) {
        mMovementThreshold = movementThreshold;
    }

    private static final String TAG = CustomTouchListener.class.getSimpleName();
    private static final long LONG_PRESS_TIMEOUT = ViewConfiguration.getLongPressTimeout();
    private final static float DEFAULT_MOVEMENT_THRESHOLD = 5f;
    private final float mMovementThreshold;

    private float x1;
    private float y1;
    private boolean isMoved = false;
    private boolean isUpped = false;
    private boolean longClickOccurred = false;

    public abstract void onTouchDown();
    public abstract void onTouchMove();
    public abstract void onTouchUp();

    @Override
    public boolean onTouch(View v, MotionEvent event) {

        switch (event.getAction()) {

            case (MotionEvent.ACTION_DOWN):
                Log.d(TAG, "ACTION_DOWN");
                resetState();
                rememberInitialXY(event);
                onTouchDown();
                startWaitingForLongClick(v);
                return true;

            case (MotionEvent.ACTION_MOVE):
                Log.d(TAG, "ACTION_MOVE");
                if (!longClickOccurred && moveThresholdExceeded(event)) {
                    isMoved = true;
                    onTouchMove();
                }
                return true;

            case (MotionEvent.ACTION_UP) :
                Log.d(TAG, "ACTION_UP");
                isUpped = true;
                if (!longClickOccurred) {
                    if (!moveThresholdExceeded(event) && v.hasOnClickListeners())
                        v.performClick();
                    else
                        onTouchUp();
                }
                return true;

            case (MotionEvent.ACTION_CANCEL):
                Log.d(TAG, "ACTION_CANCEL");
                return true;

            case (MotionEvent.ACTION_OUTSIDE):
                Log.d(TAG, "ACTION_OUTSIDE");
                return true;

            default :
                return v.onTouchEvent(event);
        }
    }


    private void rememberInitialXY(MotionEvent event) {
        x1 = event.getX();
        y1 = event.getY();
    }

    private void startWaitingForLongClick(View view) {
        view.postDelayed(() -> {
            if (!isMoved && !isUpped) {
                if (view.isLongClickable()) {
                    longClickOccurred = true;
                    view.performLongClick();
                }
            }
        }, LONG_PRESS_TIMEOUT);
    }

    private boolean moveThresholdExceeded(MotionEvent motionEvent) {
        final float deltaX = Math.abs(motionEvent.getX() - x1);
        final float deltaY = Math.abs(motionEvent.getY() - y1);
        return (deltaX > mMovementThreshold || deltaY > mMovementThreshold);
    }

    private void resetState() {
        x1 = y1 = 0f;
        isMoved = false;
        isUpped = false;
        longClickOccurred = false;
    }
}
