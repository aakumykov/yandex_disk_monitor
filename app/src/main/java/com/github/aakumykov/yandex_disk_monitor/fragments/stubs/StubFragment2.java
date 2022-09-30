package com.github.aakumykov.yandex_disk_monitor.fragments.stubs;

import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.R;

public class StubFragment2 extends Fragment {

    public static StubFragment2 create() {
        return new StubFragment2();
    }

    public StubFragment2() {
        super(R.layout.fragment_stub2);
    }
}
