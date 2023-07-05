package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.arch.core.util.Function;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.config.ErrorCountConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.image_state.BusyImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.ErrorImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.SuccessImageState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;

import java.util.List;

public class ImageViewViewModelOld extends ViewModel {

    private static final String TAG = ImageViewViewModelOld.class.getSimpleName();

    private final CloudItemRepository mCloudItemRepository;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;

    private LiveData<CloudItem> mCloudItemLiveData;

    private final MutableLiveData<PreScrolledItemsList> mPreScrolledListMutableLiveData = new MutableLiveData<>();

    private final MutableLiveData<AbstractState> mImageStateMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<SoundFileState> mSoundFileStateMutableLiveData = new MutableLiveData<>();

    private final SingleLiveEvent<TextMessage> mToastSingleLiveEvent = new SingleLiveEvent<>();


    // Статусы разных частей CloudItem приходят в одной связке, поэтому нужны переменные
    // для их индивидуального отслеживания.
    private OpState mCurrentImageState;
    private OpState mCurrentDownloadLinkState;

    private final Observer<? super CloudItem> mCloudItemObserver;

    @Nullable private LiveData<CloudItem> mItemLiveData2;
    private SoundFileState mCurrentSoundFileState;

    private PreScrolledItemsList mPreScrolledItemsList;

    private final boolean mIsFirstRun = true;
    @Nullable private String mScrollOffsetItemId;


    public ImageViewViewModelOld(CloudItemRepository cloudItemRepository,
                                 ImageDownloadingStarter imageDownloadingStarter,
                                 DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                                 SoundCheckerStarter soundCheckerStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mSoundCheckerStarter = soundCheckerStarter;

        /* Это поле с анонимным классом приходится создавать потому, что метод LiveData#removeObserver()
         не может удалить наблюдателя, если зарегистрировать его "напрямую" через this::onCloudItemChanged
         (как рекомендует Студия). При этом LeakCanary сообщает об утечки памяти при выходе ItemViewingFragmentOld. */
        mCloudItemObserver = new Observer<CloudItem>() {
            @Override
            public void onChanged(CloudItem cloudItem) {
                onCloudItemChanged(cloudItem);
            }
        };
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromOldItem();
    }


    public LiveData<AbstractState> getImageState() {
        return mImageStateMutableLiveData;
    }

    public LiveData<SoundFileState> getSoundFileState() {
        return mSoundFileStateMutableLiveData;
    }

    public LiveData<TextMessage> getToastLiveData() {
        return mToastSingleLiveEvent;
    }



    public void startWork(String itemId) {
        mCloudItemLiveData = mCloudItemRepository.getItemAsLiveData(itemId);
        mCloudItemLiveData.observeForever(mCloudItemObserver);
    }

    public void reloadCurrentItem() {

        CloudItem cloudItem = mCloudItemLiveData.getValue();

        // FIXME: обрабатывать эту ситуацию
        if (null == cloudItem) {
            Log.e(TAG, "Cloud item is null");
            return;
        }

        mCurrentImageState = null;
        mCurrentDownloadLinkState = null;
        mCurrentSoundFileState = null;

        mCloudItemRepository.resetItemState(cloudItem);
    }

    public void reloadItem(CloudItem cloudItem) {
        final OpState imageState = cloudItem.getImageState();
        switch (imageState) {
            case IDLE:
            case SUCCESS:
                resetImageState(cloudItem);
                break;

            case ERROR:
                final int errorCount = cloudItem.getImageErrorCount();
                if (errorCount < ErrorCountConfig.IMAGE_ERROR_LIMIT)
                    resetImageState(cloudItem);
                else
                    Log.e(TAG, "Слишком много ошибок загрузки изображения ("+errorCount+", допустимо "+ErrorCountConfig.IMAGE_ERROR_LIMIT+")");
                break;

            case BUSY:
                break;

            default:
                EnumUtils.throwUnknownValue(imageState);
        }
    }

    private void resetImageState(CloudItem cloudItem) {
        mCloudItemRepository.resetItemState(cloudItem);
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

    private void processImageStateOfItem(CloudItem cloudItem) {

        final OpState imageState = cloudItem.getImageState();
        if (imageState.equals(mCurrentImageState))
            return;
        mCurrentImageState = imageState;


        switch (imageState) {
            case IDLE:
                processDownloadLinkStateOfItem(cloudItem);
                break;
            case SUCCESS:
                publishImageState(new SuccessImageState(cloudItem.fileName, cloudItem.getImageFilePath()));
                break;
            case BUSY:
                publishImageState(new BusyImageState());
                break;
            case ERROR:
                publishImageState(new ErrorImageState(cloudItem.getImageError()));
                break;
            default:
                EnumUtils.throwUnknownValue(imageState);
        }
    }

    private void processDownloadLinkStateOfItem(CloudItem cloudItem) {

        // Игнорирую не изменившийся статус.
        final OpState downloadLinkState = cloudItem.getDownloadLinkState();
        if (downloadLinkState.equals(mCurrentDownloadLinkState))
            return;
        mCurrentDownloadLinkState = downloadLinkState;

        if (cloudItem.isVideo())
            processDownloadLinkStateOfVideo(cloudItem);
        else
            processDownloadLinkStateOfImage(cloudItem);
    }

    private void processDownloadLinkStateOfImage(CloudItem cloudItem) {
        final OpState downloadLinkState = cloudItem.getDownloadLinkState();
        switch (downloadLinkState) {
            case IDLE:
                startGettingDownloadLink(cloudItem);
                break;
            case SUCCESS:
                startLoadingImage(cloudItem);
                break;
            case BUSY:
                publishImageState(new BusyImageState());
                break;
            case ERROR:
                publishImageState(new ErrorImageState(cloudItem.getDownloadLinkError()));
                break;
            default:
                EnumUtils.throwUnknownValue(downloadLinkState);
        }
    }

    private void processDownloadLinkStateOfVideo(CloudItem cloudItem) {
        final OpState downloadLinkState = cloudItem.getDownloadLinkState();
        switch (downloadLinkState) {
            case IDLE:
                startGettingDownloadLink(cloudItem);
                break;
            case SUCCESS:
                break;
            case BUSY:
                publishImageState(new BusyImageState());
                break;
            case ERROR:
                publishImageState(new ErrorImageState(cloudItem.getDownloadLinkError()));
                break;
            default:
                EnumUtils.throwUnknownValue(downloadLinkState);
        }
    }

    private void processSoundFileState(CloudItem cloudItem) {

        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        if (SoundFileState.UNKNOWN.equals(soundFileState))
            checkSoundExistence(cloudItem);
        else
            publishSoundFileState(cloudItem.getSoundFileState());
    }


    private void startLoadingImage(CloudItem cloudItem) {
        mImageDownloadingStarter.loadImageFor(cloudItem);
    }

    private void startGettingDownloadLink(CloudItem cloudItem) {
        mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);
    }


    private void checkSoundExistence(CloudItem cloudItem) {
        mSoundCheckerStarter.checkSoundExists(new SoundFileInfo(cloudItem));
    }

    private void playSoundIfIntended(CloudItem cloudItem) {
        Log.d(TAG, "playSoundIfIntended()");
    }




    private void publishImageState(AbstractState state) {
        mImageStateMutableLiveData.setValue(state);
    }

    private void publishSoundFileState(SoundFileState soundFileState) {
        mSoundFileStateMutableLiveData.setValue(soundFileState);
    }


    public LiveData<List<CloudItem>> getItemList() {
        return mCloudItemRepository.getAllItems(SortingMode.BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW);
    }

    public LiveData<CloudItem> getItem(String itemId) {
        return mCloudItemRepository.getItemAsLiveData(itemId);
    }


    public void setActiveItem(@NonNull CloudItem cloudItem) {
        unsubscribeFromOldItem();
        subscribeToNewItem(cloudItem);
    }


    private void subscribeToNewItem(@NonNull CloudItem cloudItem) {
        mItemLiveData2 = mCloudItemRepository.getItemAsLiveData(cloudItem.id);
        mItemLiveData2.observeForever(mCloudItemObserver);
    }

    private void unsubscribeFromOldItem() {
        if (null != mItemLiveData2)
            mItemLiveData2.removeObserver(mCloudItemObserver);
    }


    private void onCloudItemChanged(@Nullable CloudItem cloudItem) {

        if (null == cloudItem) {
            publishImageState(new ErrorImageState(R.string.error_there_is_no_item));
            return;
        }

        processImageStateOfItem(cloudItem);

        /* Ссылку на скачивание обрабатываю, если картинка НЕ загружена. */
//        if (! OpState.SUCCESS.equals(mCurrentImageState))
//            processDownloadLinkStateOfItem(cloudItem);

        /* Звук обрабатываю, только если загружена картинка. */
//        if (OpState.SUCCESS.equals(mCurrentImageState))
//            processSoundFileState(cloudItem);
    }

    public LiveData<PreScrolledItemsList> getPreScrolledList() {
        return Transformations.switchMap(mCloudItemRepository.getAllItems(SortingMode.BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW), new Function<List<CloudItem>, LiveData<PreScrolledItemsList>>() {
            @Override
            public LiveData<PreScrolledItemsList> apply(List<CloudItem> list) {

                mPreScrolledItemsList = new PreScrolledItemsList(list, mScrollOffsetItemId);
                mPreScrolledListMutableLiveData.setValue(mPreScrolledItemsList);

                mScrollOffsetItemId = null;

                return mPreScrolledListMutableLiveData;
            }
        });
    }
}
