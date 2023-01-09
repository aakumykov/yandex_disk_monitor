package com.github.aakumykov.yandex_disk_monitor.activities.main_activity2;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.RecorderEvent2;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMain2Binding;
import com.github.aakumykov.yandex_disk_monitor.fragments.PreparationFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.TabbedFragment2;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenOrientationLocker;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class MainActivity2 extends BasicActivity {

    private FragmentManager mFragmentManager;
    private ScreenOrientationLocker mScreenOrientationLocker;
    private final EventBus mEventBus = EventBus.getDefault();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prepareLayout();
        prepareFragments(savedInstanceState);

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
        com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMain2Binding binding = ActivityMain2Binding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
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
                .replace(R.id.fragmentContainerView, fragment, null)
                .commit();
    }


    @Subscribe(sticky = true)
    public void onStartAudioRecording(RecorderEvent2.Started event) {
        mScreenOrientationLocker.lockOrientation();
        mEventBus.removeStickyEvent(event);

    }

    @Subscribe(sticky = true)
    public void onFinishAudioRecording(RecorderEvent2.Finished event) {
        mScreenOrientationLocker.restoreOrientation();
        mEventBus.removeStickyEvent(event);
    }
}
