package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.image_state.ImageStateIdle;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;

public class ImageViewVM2 extends ViewModel {

    private final MutableLiveData<AbstractState> mImageStateMutableLiveData = new MutableLiveData<>();

    public LiveData<AbstractState> getImageState() {
        return mImageStateMutableLiveData;
    }

    public void startWork(String itemId) {
        setImageState(new ImageStateIdle());
    }

    private void setImageState(AbstractState state) {
        mImageStateMutableLiveData.setValue(state);
    }
}
