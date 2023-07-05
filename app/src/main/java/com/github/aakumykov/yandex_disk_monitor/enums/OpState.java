package com.github.aakumykov.yandex_disk_monitor.enums;

public enum OpState {
    IDLE,
    BUSY,
    SUCCESS,
    ERROR;

    // Костыль, нужный для указания defaultValue в Room-аннотации к полю с типом OpState.
    public static final String IDLE_STRING = "IDLE";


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
