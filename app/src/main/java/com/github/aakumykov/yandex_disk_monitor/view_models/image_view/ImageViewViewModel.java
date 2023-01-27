package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.image_state.BusyImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.ErrorImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.SuccessImageState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;

public class ImageViewViewModel extends ViewModel {

    private static final String TAG = ImageViewViewModel.class.getSimpleName();

    private final CloudItemRepository mCloudItemRepository;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;
    private final SoundDownloadingStarter mSoundDownloadingStarter;

    private LiveData<CloudItem> mCloudItemLiveData;
    private final MutableLiveData<AbstractState> mImageStateMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<SoundFileState> mSoundFileStateMutableLiveData = new MutableLiveData<>();
    private final SingleLiveEvent<TextMessage> mToastSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<PlayerCmd> mPlayerCmdSingleLiveEvent=  new SingleLiveEvent<>();

    // Костыль против перерисовки изображения при изменении статуса звука.
    private OpState mCurrentImageState;


    public ImageViewViewModel(CloudItemRepository cloudItemRepository,
                              ImageDownloadingStarter imageDownloadingStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                              SoundCheckerStarter soundCheckerStarter,
                              SoundDownloadingStarter soundDownloadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mSoundCheckerStarter = soundCheckerStarter;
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
            Log.e(TAG, "Cloud item is null");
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

        processImageStateOfItem(cloudItem);
        processSoundFileState(cloudItem);
    }


    private void processImageStateOfItem(CloudItem cloudItem) {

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
                processDownloadLinkStateOfItem(cloudItem);
                break;
            default:
                EnumUtils.throwUnknownValue(imageState);
        }
    }

    private void processDownloadLinkStateOfItem(CloudItem cloudItem) {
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

    private void processSoundFileState(CloudItem cloudItem) {

        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        switch (soundFileState) {
            case UNKNOWN:
                checkSoundExistsRemotely(cloudItem);
                break;
            default:
                setSoundFileState(soundFileState);
        }
    }


    private void startLoadingImage(CloudItem cloudItem) {
        mImageDownloadingStarter.loadImageFor(cloudItem);
    }

    private void startGettingDownloadLink(CloudItem cloudItem) {
        mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);
    }

    private void checkSoundExistsRemotely(CloudItem cloudItem) {
        mSoundCheckerStarter.checkSoundExists(new SoundFileInfo(cloudItem));
    }


    public LiveData<AbstractState> getImageState() {
        return mImageStateMutableLiveData;
    }

    private void setImageState(AbstractState state) {
        mImageStateMutableLiveData.setValue(state);
    }


    public LiveData<SoundFileState> getSoundFileState() {
        return mSoundFileStateMutableLiveData;
    }

    private void setSoundFileState(SoundFileState soundFileState) {
        mSoundFileStateMutableLiveData.setValue(soundFileState);
    }


    public void loadSound() {

        final CloudItem cloudItem = mCloudItemLiveData.getValue();
        if (null == cloudItem) {
            sendErrorToast("CloudItem is null");
            return; }

        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        switch (soundFileState) {

            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
                sendPlayerCommand(PlayerCmd.PLAY);
                break;

            case EXISTS_REMOTELY:
                startDownloadingSound(cloudItem);
                break;

            case NOT_EXISTS_LOCALLY:
            case NOT_EXISTS_REMOTELY:
            case UPLOADING_NOW:
            case UPLOADING_ERROR:
            case RECORDING_NOW:
            case DOWNLOADING_NOW:
            case DOWNLOADING_ERROR:
            case CHECKING_NOW:
            case CHECKING_ERROR:
            case UNKNOWN:
                Log.w(TAG, "Значёк плеера при SoundFileState = "+soundFileState+" не реагирует на нажатия.");
                break;

            default:
                EnumUtils.throwUnknownValue(soundFileState);
        }
    }

    private void startDownloadingSound(@NonNull CloudItem cloudItem) {
        mSoundDownloadingStarter.loadSoundFile(cloudItem.id);
    }


    public LiveData<PlayerCmd> getPlayerCommands() {
        return mPlayerCmdSingleLiveEvent;
    }

    private void sendPlayerCommand(PlayerCmd playerCmd) {
        mPlayerCmdSingleLiveEvent.setValue(playerCmd);
    }

    public LiveData<TextMessage> getToastLiveData() {
        return mToastSingleLiveEvent;
    }

    private void sendErrorToast(String errorMsg) {
        mToastSingleLiveEvent.setValue(new SimpleTextMessage(errorMsg));
        Log.e(TAG, errorMsg);
    }

    @Nullable
    public CloudItem getCurrentItem() {
        return mCloudItemLiveData.getValue();
    }

    public boolean soundExists() {
        final CloudItem currentItem = getCurrentItem();
        if (null == currentItem)
            return false;
        return SoundFileState.EXISTS_LOCALLY.equals(currentItem.getSoundFileState());
    }
}
