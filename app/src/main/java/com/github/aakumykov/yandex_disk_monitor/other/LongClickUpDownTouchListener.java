package com.github.aakumykov.yandex_disk_monitor.other;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

public class LongClickUpDownTouchListener<T> implements View.OnTouchListener, GestureDetector.OnGestureListener {

    private static final String TAG = LongClickUpDownTouchListener.class.getSimpleName();
    private final GestureDetector mGestureDetector;
    private final Callbacks<T> mCallbacks;
    private final T mCallbacksPayload;
    private boolean mLongClickOccurs = false;

    public LongClickUpDownTouchListener(@NonNull Context context,
                                        @NonNull T callbacksPayload,
                                        @NonNull Callbacks<T> callbacks) {
        mCallbacksPayload = callbacksPayload;
        mCallbacks = callbacks;
        mGestureDetector = new GestureDetector(context, this);
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {

        final int action = event.getActionMasked();

        if (MotionEvent.ACTION_UP == action) {
            if (!mLongClickOccurs) {
                v.performClick();
                mCallbacks.onTouchClicked(mCallbacksPayload);
            }
            else
                mCallbacks.onTouchedUp(mCallbacksPayload);
        }

        return mGestureDetector.onTouchEvent(event);
    }


    private void resetLongClickFlag() {
        mLongClickOccurs = false;
    }


    // Методы интерфейса GestureDetector.OnGestureListener (начало)

    @Override
    public boolean onDown(MotionEvent e) {
        resetLongClickFlag();
        mCallbacks.onTouchedDown(mCallbacksPayload);
        return true;
    }

    @Override
    public void onLongPress(MotionEvent e) {
        mLongClickOccurs = true;
        mCallbacks.onTouchLongClicked(mCallbacksPayload);
    }

    @Override public void onShowPress(MotionEvent e) {}
    @Override public boolean onSingleTapUp(MotionEvent e) {return false;}
    @Override public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {return false;}
    @Override public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {return false;}

    // Методы интерфейса GestureDetector.OnGestureListener (конец)


    public interface Callbacks<T> {
        void onTouchedDown(T payload);
        void onTouchedUp(T payload);
        void onTouchClicked(T payload);
        void onTouchLongClicked(T payload);
    }
}
