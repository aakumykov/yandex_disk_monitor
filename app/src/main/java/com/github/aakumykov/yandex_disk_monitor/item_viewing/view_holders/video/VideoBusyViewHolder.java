package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.video;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;
import androidx.work.Data;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.PreviewViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.workers.VideoDownloadingWorker;
import com.github.abdularis.buttonprogress.DownloadButtonProgress;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.UUID;

public class VideoBusyViewHolder extends PreviewViewHolder {

    private static final String TAG = VideoBusyViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;
    private final DownloadButtonProgress mDownloadingProgressView;
    private final VideoDownloadingStarter mVideoDownloadingStarter;
    private final WorkManager mWorkManager;
    private final CloudItemRepository mCloudItemRepository;
    private final LifecycleOwner mLifecycleOwner;

    public VideoBusyViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                               VideoDownloadingStarter videoDownloadingStarter,
                               WorkManager workManager,
                               CloudItemRepository cloudItemRepository,
                               LifecycleOwner lifecycleOwner
    ) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
        mDownloadingProgressView = itemView.findViewById(R.id.downloadingProgressView);
        mVideoDownloadingStarter = videoDownloadingStarter;

        mWorkManager = workManager;
        mCloudItemRepository = cloudItemRepository;
        mLifecycleOwner = lifecycleOwner;

        mDownloadingProgressView.setOnClickListener(v -> stopDownloadingVideo());
    }

    @Override
    public ImageView getPreviewView() {
        return mPreviewView;
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        subscribeToDownloadingProgress();
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {
        stopDownloadingVideo();
    }

    private void stopDownloadingVideo() {
        mVideoDownloadingStarter.cancelLoadingVideo(getCurrentItem().id);
    }

    private void subscribeToDownloadingProgress() {
        try {
            final UUID workId = UUID.fromString(mCloudItemRepository.getVideoDownloadingWorkId(getCurrentItem().id));

            mWorkManager.getWorkInfoByIdLiveData(workId).observe(mLifecycleOwner, new Observer<WorkInfo>() {
                @Override
                public void onChanged(WorkInfo workInfo) {

                    if (null == workInfo)
                        return;

                    Data data = workInfo.getProgress();

                    final float progressPercent = data.getFloat(VideoDownloadingWorker.PROGRESS, 0f);
                    int progress = (int) (progressPercent * 100f);

//                    Log.d(TAG, "progress: "+progressPercent+", progress: "+progress);

                    mDownloadingProgressView.setDeterminate();
                    mDownloadingProgressView.setCurrentProgress(progress);
                }
            });
        }
        catch (IllegalArgumentException e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
        }
    }
}
