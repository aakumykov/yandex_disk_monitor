package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.FileNameGenerator
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem
import java.io.File

class TempFileHelper(private val tempDir: File, private val fileNameGenerator: FileNameGenerator) {

    fun tempFileFor(cloudItem: CloudItem): File {
        return File(tempDir, fileNameGenerator.fileNameFor(cloudItem));
    }
}
