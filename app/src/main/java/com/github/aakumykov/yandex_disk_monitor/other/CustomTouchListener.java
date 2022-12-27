package com.github.aakumykov.yandex_disk_monitor.other;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Класс слушает события прикосновения к View, взывая методы onTouchDown(), onTouchMove(), onTouchUp()
 * в соответствующие фазы взаимодействия с View. Выявляет условия возникновения событий Click и LongClick,
 * вызывая view.performClick() и view.performLongClick() соответственно (если эти слушатели установлены).
 * Условие для Click - движение ("move") после события "down" не должно превышать порог
 * (по умолчанию 5 точек, меняется через конструктор).
 * LongClick имеет те же ограничения, что и Click, и вызывается через промежуток времени,
 * определённый в системе (ViewConfiguration.getLongPressTimeout()).
 * Имеет параметры конструктора, которые позволяют определить, вызывать ли событие UP после Click,
 * LongClick; вызывать ли MOVE после LongClick.
 */
public abstract class CustomTouchListener implements View.OnTouchListener {

    private static final String TAG = CustomTouchListener.class.getSimpleName();


    public CustomTouchListener() {
        mMovementThreshold = DEFAULT_MOVEMENT_THRESHOLD;
    }

    public CustomTouchListener(float movementThreshold) {
        mMovementThreshold = movementThreshold;
    }

    public CustomTouchListener(boolean riseUpEventAfterClick,
                               boolean riseUpEventAfterLongClick,
                               boolean riseMoveEventAfterLongClick) {
        mRiseUpEventAfterClick = riseUpEventAfterClick;
        mRiseUpEventAfterLongClick = riseUpEventAfterLongClick;
        mRiseMoveEventAfterLongClick = riseMoveEventAfterLongClick;
        mMovementThreshold = DEFAULT_MOVEMENT_THRESHOLD;
    }

    public CustomTouchListener(float movementThreshold,
                               boolean riseUpEventAfterClick,
                               boolean riseUpEventAfterLongClick,
                               boolean riseMoveEventAfterLongClick) {
        mMovementThreshold = movementThreshold;
        mRiseUpEventAfterClick = riseUpEventAfterClick;
        mRiseUpEventAfterLongClick = riseUpEventAfterLongClick;
        mRiseMoveEventAfterLongClick = riseMoveEventAfterLongClick;
    }


    private static final long LONG_PRESS_TIMEOUT = ViewConfiguration.getLongPressTimeout();
    private final static float DEFAULT_MOVEMENT_THRESHOLD = 5f;
    private final float mMovementThreshold;

    private float x1;
    private float y1;
    private boolean isMoved = false;
    private boolean isUpped = false;
    private boolean longClickOccurred = false;

    private boolean mRiseUpEventAfterClick = false;
    private boolean mRiseUpEventAfterLongClick = false;
    private boolean mRiseMoveEventAfterLongClick = false;

    private boolean mIsEnabled = true;


    public abstract void onTouchDown();

    public abstract void onTouchMove();

    public abstract void onTouchUp();


    @Override
    public boolean onTouch(View v, MotionEvent event) {

        if (!mIsEnabled)
            return v.onTouchEvent(event);


        switch (event.getAction()) {

            case (MotionEvent.ACTION_DOWN):
                resetState();
                rememberInitialXY(event);
                onTouchDown();
                waitForLongClick(v);
                return true;

            case (MotionEvent.ACTION_MOVE):
                if (moveThresholdExceeded(event)) {
                    if (!longClickOccurred) {
                        isMoved = true;
                        onTouchMove();
                    }
                    else {
                        if (mRiseMoveEventAfterLongClick) {
                            isMoved = true;
                            onTouchMove();
                        }
                    }
                }
                return true;

            case (MotionEvent.ACTION_UP):
                isUpped = true;

                if (longClickOccurred) {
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


    public void setRiseUpEventAfterClick(boolean riseUpEventAfterClick) {
        this.mRiseUpEventAfterClick = riseUpEventAfterClick;
    }

    public void setRiseUpEventAfterLongClick(boolean riseUpEventAfterLongClick) {
        this.mRiseUpEventAfterLongClick = riseUpEventAfterLongClick;
    }

    public void setRiseMoveEventAfterLongClick(boolean riseMoveEventAfterLongClick) {
        mRiseMoveEventAfterLongClick = riseMoveEventAfterLongClick;
    }


    private void rememberInitialXY(MotionEvent event) {
        x1 = event.getX();
        y1 = event.getY();
    }

    private void waitForLongClick(View view) {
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

    public void setEnabled(boolean isEnabled) {
        mIsEnabled = isEnabled;
    }
}
