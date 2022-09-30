package com.github.aakumykov.yandex_disk_monitor.fragments.stubs;

import androidx.fragment.app.Fragment;

import com.github.aakumykov.yandex_disk_monitor.R;

public class StubFragment1 extends Fragment {


    public static StubFragment1 create() {
        return new StubFragment1();
    }

    public StubFragment1() {
        super(R.layout.fragment_stub1);
    }
}
