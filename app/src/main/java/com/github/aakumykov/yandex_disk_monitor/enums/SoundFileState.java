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

    DOWNLOADING_NOW,
    DOWNLOADING_ERROR,

    UPLOADING_NOW,
    UPLOADING_ERROR,

    PLAYING_NOW,
    PAUSED,
}
