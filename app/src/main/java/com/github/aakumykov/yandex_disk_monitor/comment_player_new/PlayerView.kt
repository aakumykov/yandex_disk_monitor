package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.widget.ImageView

interface PlayerView {
    fun getPlayPauseButton(): ImageView // TODO: возвращать PlayerButton
    fun getStopButton(): ImageView
}
