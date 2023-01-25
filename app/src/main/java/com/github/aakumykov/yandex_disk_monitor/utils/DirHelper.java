package com.github.aakumykov.yandex_disk_monitor.utils;

import java.io.File;
import java.io.IOException;

public class DirHelper {

    /**
     * Создаёт дерево каталогов, если таковое не существует.
     * @param dir Имя создаваемого каталога
     *            (может быть вложенным, тогда будут созданы промежуточные каталоги).
     * @throws IOException Обычное исключение при работе с файлами.
     */
    public static void createIfNotExists(File dir) throws IOException {
        if (!dir.exists())
            if (!dir.mkdirs())
                throw new IOException("Ошибка создания каталога '"+dir.getAbsolutePath()+"'");
    }
}
