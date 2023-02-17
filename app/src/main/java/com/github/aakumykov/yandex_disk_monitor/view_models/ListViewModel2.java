package com.github.aakumykov.yandex_disk_monitor.view_models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.SoundDownloader;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.PreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;

import java.util.List;

public class ListViewModel2 extends ViewModel {

    private final CloudItemRepository mCloudItemRepository;
    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
//    private final SoundCheckerStarter mSoundCheckerStarter;
    private final SoundDownloader mSoundDownloader;

    private LiveData<List<SoundFileInfo>> mSoundNeedingListLiveData;
    private LiveData<List<PreviewInfo>> mPreviewNeedingListLiveData;
    private LiveData<List<DownloadLinkInfo>> mDownloadLinkNeedingListLiveData;

    public ListViewModel2(CloudItemRepository cloudItemRepository,
                          PreviewDownloadStarter previewDownloadStarter,
                          DownloadLinkLoadingStarter downloadLinkLoadingStarter,
//                          SoundCheckerStarter soundCheckerStarter
                          SoundDownloader soundDownloader
    ) {
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadStarter = previewDownloadStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
//        mSoundCheckerStarter = soundCheckerStarter;
        mSoundDownloader = soundDownloader;

        subscribeToListChanges();
    }


    public LiveData<List<CloudItem>> getList() {
        return mCloudItemRepository.getAllItems(SortingMode.TIME_REVERSE);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mSoundDownloader.release();
        unsubscribeFromListChanges();
    }


    private void subscribeToListChanges() {
        mSoundNeedingListLiveData = mCloudItemRepository.getSoundInfoNeedingItem();
        mSoundNeedingListLiveData.observeForever(this::onSoundNeedingListChanged);

        mDownloadLinkNeedingListLiveData = mCloudItemRepository.getDownloadLinkNeedingItems();
        mDownloadLinkNeedingListLiveData.observeForever(this::onDownloadLinkNeedingListChanged);

        mPreviewNeedingListLiveData = mCloudItemRepository.getPreviewNeedingItems();
        mPreviewNeedingListLiveData.observeForever(this::onPreviewNeedingListChanged);
    }

    private void unsubscribeFromListChanges() {
        mPreviewNeedingListLiveData.removeObserver(this::onPreviewNeedingListChanged);
        mDownloadLinkNeedingListLiveData.removeObserver(this::onDownloadLinkNeedingListChanged);
        mSoundNeedingListLiveData.removeObserver(this::onSoundNeedingListChanged);
    }


    private void onPreviewNeedingListChanged(List<PreviewInfo> list) {
        for (PreviewInfo previewInfo : list)
            mPreviewDownloadStarter.loadPreviewFor(previewInfo);
    }

    private void onDownloadLinkNeedingListChanged(List<DownloadLinkInfo> list) {
        for (DownloadLinkInfo downloadLinkInfo : list)
            mDownloadLinkLoadingStarter.getDownloadLinkFor(downloadLinkInfo);
    }

    private void onSoundNeedingListChanged(List<SoundFileInfo> soundFileInfoList) {
        for (SoundFileInfo soundFileInfo : soundFileInfoList) {
//            mSoundCheckerStarter.checkSoundExists(soundFileInfo);
            mSoundDownloader.downloadSoundFor(soundFileInfo.id);
        }
    }
}
