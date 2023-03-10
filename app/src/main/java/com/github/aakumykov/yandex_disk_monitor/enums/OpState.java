package com.github.aakumykov.yandex_disk_monitor.enums;

public enum OpState {
    IDLE,
    BUSY,
    SUCCESS,
    ERROR;

    public static boolean isBusy(OpState state) {
        return BUSY.equals(state);
    }

    public static boolean isIdle(OpState state) {
        return IDLE.equals(state);
    }

    public static boolean isError(OpState state) {
        return ERROR.equals(state);
    }

    public static boolean isSuccess(OpState opState) {
        return SUCCESS.equals(opState);
    }
}
