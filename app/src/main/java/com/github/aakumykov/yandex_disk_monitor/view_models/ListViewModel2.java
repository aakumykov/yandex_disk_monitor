package com.github.aakumykov.yandex_disk_monitor.view_models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.PreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;

import java.util.List;

public class ListViewModel2 extends ViewModel {

    private final CloudItemRepository mCloudItemRepository;
    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;

    private LiveData<List<SoundFileInfo>> mSoundNeedingListLiveData;
    private LiveData<List<PreviewInfo>> mPreviewNeedingListLiveData;
    private LiveData<List<DownloadLinkInfo>> mDownloadLinkNeedingListLiveData;

    private Observer<List<SoundFileInfo>> mSoundFileInfoObserver;
    private Observer<List<PreviewInfo>> mPreviewInfoObserver;
    private Observer<List<DownloadLinkInfo>> mDownloadLinkInfoObserver;

    public ListViewModel2(CloudItemRepository cloudItemRepository,
                          PreviewDownloadStarter previewDownloadStarter,
                          DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                          SoundCheckerStarter soundCheckerStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadStarter = previewDownloadStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mSoundCheckerStarter = soundCheckerStarter;

        prepareObservers();
        subscribeToListChanges();
    }


    public LiveData<List<CloudItem>> getList() {
        return mCloudItemRepository.getAllItems(SortingMode.TIME_REVERSE);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromListChanges();
    }

    private void prepareObservers() {

        mSoundFileInfoObserver = new Observer<List<SoundFileInfo>>() {
            @Override
            public void onChanged(List<SoundFileInfo> soundFileInfoList) {
                onSoundNeedingListChanged(soundFileInfoList);
            }
        };

        mPreviewInfoObserver = new Observer<List<PreviewInfo>>() {
            @Override
            public void onChanged(List<PreviewInfo> previewInfoList) {
                onPreviewNeedingListChanged(previewInfoList);
            }
        };

        mDownloadLinkInfoObserver = new Observer<List<DownloadLinkInfo>>() {
            @Override
            public void onChanged(List<DownloadLinkInfo> downloadLinkInfoList) {
                onDownloadLinkNeedingListChanged(downloadLinkInfoList);
            }
        };
    }

    private void subscribeToListChanges() {
        mSoundNeedingListLiveData = mCloudItemRepository.getSoundInfoNeedingItem();
        mSoundNeedingListLiveData.observeForever(this.mSoundFileInfoObserver);

        mDownloadLinkNeedingListLiveData = mCloudItemRepository.getDownloadLinkNeedingItems();
        mDownloadLinkNeedingListLiveData.observeForever(this.mDownloadLinkInfoObserver);

        mPreviewNeedingListLiveData = mCloudItemRepository.getPreviewNeedingItems();
        mPreviewNeedingListLiveData.observeForever(this.mPreviewInfoObserver);
    }

    private void unsubscribeFromListChanges() {
        mPreviewNeedingListLiveData.removeObserver(this.mPreviewInfoObserver);
        mDownloadLinkNeedingListLiveData.removeObserver(this.mDownloadLinkInfoObserver);
        mSoundNeedingListLiveData.removeObserver(this.mSoundFileInfoObserver);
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
        for (SoundFileInfo soundFileInfo : soundFileInfoList)
            mSoundCheckerStarter.checkSoundExists(soundFileInfo);
    }
}
