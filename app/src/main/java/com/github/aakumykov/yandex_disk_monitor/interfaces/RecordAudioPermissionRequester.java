package com.github.aakumykov.yandex_disk_monitor.interfaces;

public interface RecordAudioPermissionRequester {
    void requestRecordAudioPermission(Runnable onPermissionGrantedRunnable);
}
