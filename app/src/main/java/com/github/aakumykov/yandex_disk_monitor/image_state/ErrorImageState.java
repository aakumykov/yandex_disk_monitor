package com.github.aakumykov.yandex_disk_monitor.image_state;

import androidx.annotation.StringRes;

import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.ImageInfo;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.some_state.ErrorState;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class ErrorImageState extends ErrorState {

    public ErrorImageState(@StringRes int strRes) {
        super(new SimpleTextMessage(strRes));
    }

    public ErrorImageState(TextMessage textMessage) {
        super(textMessage);
    }

    public ErrorImageState(Throwable error) {
        super(new SimpleTextMessage(ExceptionUtils.getErrorMessage(error)));
    }

    public ErrorImageState(String errorMsg) {
        super(new SimpleTextMessage(errorMsg));
    }

    public ErrorImageState(ImageInfo imageInfo) {
        super(new SimpleTextMessage(imageInfo.imageError));
    }
}
