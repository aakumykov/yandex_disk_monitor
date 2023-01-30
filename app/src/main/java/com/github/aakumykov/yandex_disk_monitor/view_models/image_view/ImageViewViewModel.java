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
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.ImageInfo;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;

public class ImageViewViewModel extends ViewModel {

    private static final String TAG = ImageViewViewModel.class.getSimpleName();

    private final CloudItemRepository mCloudItemRepository;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final SoundDownloadingStarter mSoundDownloadingStarter;

    private LiveData<CloudItem> mCloudItemLiveData;
    private LiveData<ImageInfo> mImageInfoLiveData;
    private LiveData<DownloadLinkInfo> mDownloadLinkLiveData;

    private final MutableLiveData<AbstractState> mImageStateMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<SoundFileState> mSoundFileStateMutableLiveData = new MutableLiveData<>();

    private final SingleLiveEvent<TextMessage> mToastSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<PlayerCmd> mPlayerCmdSingleLiveEvent=  new SingleLiveEvent<>();

    // Костыль против перерисовки изображения при изменении статуса звука.
    // TODO: м. стать не нужным при разделении данных
    private OpState mCurrentImageState;


    public ImageViewViewModel(CloudItemRepository cloudItemRepository,
                              ImageDownloadingStarter imageDownloadingStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                              SoundDownloadingStarter soundDownloadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mSoundDownloadingStarter = soundDownloadingStarter;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
//        mCloudItemLiveData.removeObserver(this::onCloudItemChanged);
        mImageInfoLiveData.removeObserver(this::onImageInfoChanged);
        mDownloadLinkLiveData.removeObserver(this::onDownloadLinkInfoChanged);
    }


    public void startWork(String itemId) {
//        mCloudItemLiveData = mCloudItemRepository.getItemAsLiveData(itemId);
//        mCloudItemLiveData.observeForever(this::onCloudItemChanged);

        mImageInfoLiveData = mCloudItemRepository.getImageInfoLiveData(itemId);
        mImageInfoLiveData.observeForever(this::onImageInfoChanged);

        mDownloadLinkLiveData = mCloudItemRepository.getDownloadLinkInfoLiveData(itemId);
        mDownloadLinkLiveData.observeForever(this::onDownloadLinkInfoChanged);
    }

    public void reloadItem() {
        CloudItem cloudItem = mCloudItemLiveData.getValue();

        // FIXME: обрабатывать эту ситуацию
        if (null == cloudItem) {
            Log.e(TAG, "Cloud item is null");
            return;
        }

        resetImageState(cloudItem);

//        if (cloudItem.hasDownloadLink())
//            startLoadingImage(cloudItem);
//        else
//            startGettingDownloadLink(cloudItem);
    }

    private void resetImageState(@NonNull CloudItem cloudItem) {
        mCurrentImageState = null;
        mCloudItemRepository.resetImageState(cloudItem);
    }



    private void onImageInfoChanged(ImageInfo imageInfo) {
        switch (imageInfo.state) {
            case IDLE:
                Log.d(TAG, "onImageInfoChanged(), IDLE");
                break;
            case BUSY:
                setImageState(new BusyImageState());
                break;
            case SUCCESS:
                setImageState(new SuccessImageState(imageInfo.fileName, imageInfo.imageFilePath));
                break;
            case ERROR:
                setImageState(new ErrorImageState(imageInfo));
                break;
            default:
                EnumUtils.throwUnknownValue(imageInfo.state);
        }
    }

    private void onDownloadLinkInfoChanged(DownloadLinkInfo downloadLinkInfo) {
        switch (downloadLinkInfo.state) {
            case IDLE:
                startGettingDownloadLink(downloadLinkInfo);
                break;
            case BUSY:
                // TODO: объединить это в одно...
                setImageState(new BusyImageState());
                break;
            case SUCCESS:
                Log.d(TAG, "onDownloadLinkInfoChanged(), SUCCESS");
                break;
            case ERROR:
                break;
            default:
                EnumUtils.throwUnknownValue(downloadLinkInfo.state);
        }
    }

    private void onCloudItemChanged(@Nullable CloudItem cloudItem) {

        if (null == cloudItem) {
            setImageState(new ErrorImageState(R.string.error_there_is_no_item));
            return;
        }

        processImageStateOfItem(cloudItem);
        processDownloadLinkStateOfItem(cloudItem);
//        processSoundFileState(cloudItem);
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
//                processDownloadLinkStateOfItem(cloudItem);
                Log.d(TAG, "processImageStateOfItem()");
                break;
            default:
                EnumUtils.throwUnknownValue(imageState);
        }
    }

    private void processDownloadLinkStateOfItem(CloudItem cloudItem) {

        /*final OpState downloadLinkState = cloudItem.getDownloadLinkState();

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
        }*/
    }

    private void processSoundFileState(CloudItem cloudItem) {
        setSoundFileState(cloudItem.getSoundFileState());
    }


    private void startLoadingImage(ImageInfo imageInfo) {
        mImageDownloadingStarter.loadImageFor(imageInfo);
    }

    private void startGettingDownloadLink(DownloadLinkInfo downloadLinkInfo) {
        mDownloadLinkLoadingStarter.getDownloadLinkFor(downloadLinkInfo);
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
