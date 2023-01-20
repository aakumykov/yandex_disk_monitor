package com.github.aakumykov.yandex_disk_monitor.activities.main_activity2;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.ItemEventsDispatcher;
import com.github.aakumykov.yandex_disk_monitor.ItemInputEvent;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.RecorderViewController;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMain2Binding;
import com.github.aakumykov.yandex_disk_monitor.fragments.PreparationFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.TabbedFragment2;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenOrientationLocker;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class MainActivity2 extends BasicActivity {

    private static final String TAG = MainActivity2.class.getSimpleName();
    private ActivityMain2Binding mBinding;
    private FragmentManager mFragmentManager;
    private ScreenOrientationLocker mScreenOrientationLocker;
    private RecorderViewController mRecorderViewController;
//    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();
    private final EventBus mEventBus = EventBus.getDefault();
    // ItemEventsDispatcher нужно просто создать.
    private final ItemEventsDispatcher mItemEventsDispatcher = App.getAppComponentStatic().getInputEventManager();


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prepareLayout();
        prepareFragments(savedInstanceState);

        mRecorderViewController = new RecorderViewController(mBinding.recorderView);
        mScreenOrientationLocker = new ScreenOrientationLocker(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        mEventBus.register(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        mEventBus.unregister(this);
    }

    private void prepareLayout() {
        mBinding = ActivityMain2Binding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());
    }

    private void prepareFragments(@Nullable Bundle savedInstanceState) {

        mFragmentManager = getSupportFragmentManager();

        if (null == savedInstanceState) {
            if (!App.preferences().getPreparationIsDone())
                setFragment(PreparationFragment.create());
            else
                setFragment(TabbedFragment2.create());
        }
    }

    /**
     * Отображает фрагмент, очищая стопку фрагментов.
     * @param fragment
     */
    private void setFragment(@NonNull Fragment fragment) {

        mFragmentManager.clearBackStack(null);

        mFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .add(R.id.fragmentContainerView, fragment, null)
                .commitNow();
    }


    // Запросы на начало и прекращение записи
    @Subscribe(sticky = true)
    public void onRecordingStartRequested(RecordingEvent.StartRequested event) {
        mEventBus.postSticky(new RecordingEvent.Started(event.cloudItem));
    }

    @Subscribe(sticky = true)
    public void onRecordingStopRequested(RecordingEvent.StopRequested event) {
        mEventBus.postSticky(new RecordingEvent.Stopped(event.cloudItem));
    }


    // Начало и прекращение записи
    @Subscribe(sticky = true)
    public void onRecordingStarted(RecordingEvent.Started event) {
        mScreenOrientationLocker.lockOrientation();
        mRecorderViewController.showRecorderView();
    }

    @Subscribe(sticky = true)
    public void onRecordingStopped(RecordingEvent.Stopped event) {
        mRecorderViewController.hideRecorderView();
        mScreenOrientationLocker.restoreOrientation();
    }


    @Subscribe
    void onItemTouchUpEvent(ItemInputEvent.TouchUp event) {
        Log.d(TAG, "onItemTouchUpEvent()");
    }
}