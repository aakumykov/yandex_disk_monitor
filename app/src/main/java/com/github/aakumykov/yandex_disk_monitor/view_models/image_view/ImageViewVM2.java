package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.image_state.ImageStateIdle;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;

import java.io.File;

public class ImageViewVM2 extends ViewModel {

    private final ImageFileRepository mImageFileRepository;
    private final MutableLiveData<AbstractState> mImageStateMutableLiveData = new MutableLiveData<>();

    public ImageViewVM2() {
        mImageFileRepository = new ImageFileRepository(new File(DirsConfig.IMAGES_DIR_NAME));
    }


    public void startWork(String itemId) {

        setImageState(new ImageStateIdle());


    }


    public LiveData<AbstractState> getImageState() {
        return mImageStateMutableLiveData;
    }

    private void setImageState(AbstractState state) {
        mImageStateMutableLiveData.setValue(state);
    }
}
