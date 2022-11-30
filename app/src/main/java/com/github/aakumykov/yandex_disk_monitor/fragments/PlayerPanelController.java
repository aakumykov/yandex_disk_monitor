package com.github.aakumykov.yandex_disk_monitor.fragments;

public interface PlayerPanelController {
    void setPlayerPanelIdle();
    void setPlayerPanelWaiting();
    void setPlayerPanelReady();
    void setPlayerPanelPlaying();
    void setPlayerPanelPaused();
    void setPlayerPanelStopped();
    void setPlayerPanelError();
}
