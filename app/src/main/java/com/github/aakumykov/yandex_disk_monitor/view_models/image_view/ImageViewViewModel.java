package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundState;
import com.github.aakumykov.yandex_disk_monitor.image_state.BusyImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.ErrorImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.SuccessImageState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;

import java.io.File;

public class ImageViewViewModel extends ViewModel {

    private static final String TAG = ImageViewViewModel.class.getSimpleName();

    private final CloudItemRepository mCloudItemRepository;
    private final SoundLocalDataSource mSoundLocalDataSource;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final SoundDownloadingStarter mSoundDownloadingStarter;

    private LiveData<CloudItem> mCloudItemLiveData;
    private final MutableLiveData<AbstractState> mImageStateMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<SoundState> mSoundStateMutableLiveData = new MutableLiveData<>();
    private final SingleLiveEvent<TextMessage> mToastSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<PlayerCmd> mPlayerCmdSingleLiveEvent = new SingleLiveEvent<>();
    // TODO: объединить это с SoundState?
    private final SingleLiveEvent<String> mSoundFilePathSingleLiveEvent = new SingleLiveEvent<>();

    // Костыль против перерисовки изображения при изменении статуса звука.
    private OpState mCurrentImageState;


    public ImageViewViewModel(CloudItemRepository cloudItemRepository,
                              SoundLocalDataSource soundLocalDataSource,
                              ImageDownloadingStarter imageDownloadingStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                              SoundDownloadingStarter soundDownloadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mSoundLocalDataSource = soundLocalDataSource;
        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mSoundDownloadingStarter = soundDownloadingStarter;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mCloudItemLiveData.removeObserver(this::onCloudItemChanged);
    }


    public void startWork(String itemId) {

        mCloudItemLiveData = mCloudItemRepository.getItemAsLiveData(itemId);

        mCloudItemLiveData.observeForever(this::onCloudItemChanged);
    }

    public void reloadImage() {
        CloudItem cloudItem = mCloudItemLiveData.getValue();

        if (null == cloudItem) {
            Log.e(TAG, "Cloid item is null");
            return;
        }

        if (cloudItem.hasDownloadLink())
            startLoadingImage(cloudItem);
        else
            startGettingDownloadLink(cloudItem);
    }


    private void onCloudItemChanged(@Nullable CloudItem cloudItem) {

        if (null == cloudItem) {
            setImageState(new ErrorImageState(R.string.error_there_is_no_item));
            return;
        }

        processImageState(cloudItem);
        processSoundState(cloudItem);
    }


    private void processImageState(CloudItem cloudItem) {

        final OpState imageState = cloudItem.getImageState();

        if (imageState.equals(mCurrentImageState))
            return;
        mCurrentImageState = imageState;

        switch (imageState) {
            case SUCCESS:
                setImageState(new SuccessImageState(cloudItem.fileName, cloudItem.getImageFilePath()));
                break;
            case BUSY:
                setImageState(new BusyImageState());
                break;
            case ERROR:
                setImageState(new ErrorImageState(cloudItem.getImageError()));
                break;
            case IDLE:
                processDownloadLinkState(cloudItem);
                break;
            default:
                EnumUtils.throwUnknownValue(imageState);
        }
    }

    private void processDownloadLinkState(CloudItem cloudItem) {
        final OpState downloadLinkState = cloudItem.getDownloadLinkState();
        switch (downloadLinkState) {
            case IDLE:
                startGettingDownloadLink(cloudItem);
                break;
            case SUCCESS:
                startLoadingImage(cloudItem);
                break;
            case BUSY:
                setImageState(new BusyImageState());
                break;
            case ERROR:
                setImageState(new ErrorImageState(cloudItem.getDownloadLinkError()));
                break;
            default:
                EnumUtils.throwUnknownValue(downloadLinkState);
        }
    }

    private void startLoadingImage(CloudItem cloudItem) {
        mImageDownloadingStarter.loadImageFor(cloudItem);
    }

    private void startGettingDownloadLink(CloudItem cloudItem) {
        mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);
    }


    private void processSoundState(CloudItem cloudItem) {
        
        final SoundState soundState = cloudItem.getSoundState();

        setSoundState(soundState);
        
        switch (soundState) {
            case UNKNOWN:

                break;

            case PLAYING_NOW:
                break;

            case PAUSED:
                break;

            case CHECKING_NOW:
                break;
            case CHECKING_ERROR:
                break;

            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
                publishSoundFilePath(cloudItem.id);
                break;

            case NOT_EXISTS_LOCALLY:
                break;
            case EXISTS_REMOTELY:
                break;
            case NOT_EXISTS_REMOTELY:
                break;
            case DOWNLOADING_NOW:
                break;
            case DOWNLOADING_ERROR:
                break;
            case UPLOADING_NOW:
                break;
            case UPLOADING_ERROR:
                break;

            default:
                EnumUtils.throwUnknownValue(soundState);
        }
    }


    public LiveData<AbstractState> getImageState() {
        return mImageStateMutableLiveData;
    }

    private void setImageState(AbstractState state) {
        mImageStateMutableLiveData.setValue(state);
    }


    public LiveData<SoundState> getSoundState() {
        return mSoundStateMutableLiveData;
    }

    private void setSoundState(SoundState soundState) {
        mSoundStateMutableLiveData.setValue(soundState);
    }


    public void onSoundClicked() {

        final CloudItem cloudItem = mCloudItemLiveData.getValue();
        if (null == cloudItem) {
            sendErrorToast("CloudItem is null");
            return;
        }

        final SoundState soundState = cloudItem.getSoundState();
        switch (soundState) {

            case PLAYING_NOW:
                sendPlayerCmd(PlayerCmd.PAUSE);
                break;

            case PAUSED:
            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
                sendPlayerCmd(PlayerCmd.PLAY);
                break;

            case EXISTS_REMOTELY:
                startDownloadingSound(cloudItem);
                break;

            default:
                break;
        }
    }

    private void startDownloadingSound(@NonNull CloudItem cloudItem) {
        mSoundDownloadingStarter.loadSoundFile(cloudItem.id);
    }


    public LiveData<PlayerCmd> getPlayerCommandLiveEvent() {
        return mPlayerCmdSingleLiveEvent;
    }

    private void sendPlayerCmd(PlayerCmd playerCmd) {
        mPlayerCmdSingleLiveEvent.setValue(playerCmd);
    }

    public LiveData<TextMessage> getToastLiveEvent() {
        return mToastSingleLiveEvent;
    }

    private void sendErrorToast(String errorMsg) {
        mToastSingleLiveEvent.setValue(new SimpleTextMessage(errorMsg));
        Log.e(TAG, errorMsg);
    }


    public LiveData<String> getSoundFilePathLiveEvent() {
        return mSoundFilePathSingleLiveEvent;
    }

    private void publishSoundFilePath(String itemId) {
        final File file = mSoundLocalDataSource.tempFileFor(itemId);
        final String filePath = file.getAbsolutePath();
        mSoundFilePathSingleLiveEvent.setValue(filePath);
    }
}
