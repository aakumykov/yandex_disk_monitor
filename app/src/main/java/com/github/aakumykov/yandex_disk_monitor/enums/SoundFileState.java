package com.github.aakumykov.yandex_disk_monitor.enums;

public enum SoundFileState {
    UNKNOWN,

    CHECKING_NOW,
    CHECKING_ERROR,

    EXISTS_BOTH,

    EXISTS_REMOTELY,
    NOT_EXISTS_REMOTELY,

    EXISTS_LOCALLY,
    NOT_EXISTS_LOCALLY,

    RECORDING_NOW,

    DOWNLOADING_NOW,
    DOWNLOADING_ERROR,

    UPLOADING_NOW,
    UPLOADING_ERROR,

    PLAYING,
    PAUSED,
    STOPPED,
    PLAYING_ERROR;

    public static boolean existsLocally(SoundFileState soundFileState) {
        return EXISTS_LOCALLY == soundFileState ||
                EXISTS_BOTH == soundFileState ||
                PLAYING == soundFileState ||
                PAUSED == soundFileState ||
                STOPPED == soundFileState;
    }
}
