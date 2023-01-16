package com.github.aakumykov.yandex_disk_monitor.fragments;

public abstract class ItemTouchEvent {

    public static class Clicked extends ItemTouchEvent {}
    public static class LongClicked extends ItemTouchEvent {}
    public static class TouchedDown extends ItemTouchEvent {}
    public static class TouchedUp extends ItemTouchEvent {}
}
