package com.github.aakumykov.yandex_disk_monitor.comment_recorder;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.TempFileCreator2;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundDataSource2;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.io.IOException;

import javax.inject.Inject;

public class CommentRecorder {

    private final AudioRecorder mAudioRecorder;
    private final SoundLocalDataSource2 mSoundLocalDataSource2;
    private final TempFileCreator2 mTempFileCreator2;
    private final SoundUploadingStarter mSoundUploadingStarter;
    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();

    private CloudItem mCloudItem;
    private File mTempRecordingFile;


    @Inject
    public CommentRecorder(AudioRecorder audioRecorder,
                           SoundLocalDataSource2 soundLocalDataSource2,
                           TempFileCreator2 tempFileCreator2,
                           SoundUploadingStarter soundUploadingStarter
    ) {
        mAudioRecorder = audioRecorder;
        mSoundLocalDataSource2 = soundLocalDataSource2;
        mTempFileCreator2 = tempFileCreator2;
        mSoundUploadingStarter = soundUploadingStarter;
    }

    public void startRecordAudio(CloudItem cloudItem) {
        if (mAudioRecorder.isRecordingNow())
            return;

        mCloudItem = cloudItem;

        try {
            mTempRecordingFile = mTempFileCreator2.createTempFileFor(cloudItem);
            mAudioRecorder.startRecording(mTempRecordingFile);
            mEventBus.post(new RecordingEvent.Started(mCloudItem));
        }
        catch (IOException e) {

        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopRecordAudio() {
        if (!mAudioRecorder.isRecordingNow())
            return;

        mAudioRecorder.stopRecording();

        try {
            mSoundLocalDataSource2.putSoundFile(mTempRecordingFile, mCloudItem);
            mSoundUploadingStarter.uploadSoundForItem(mTempRecordingFile, mCloudItem);

            mEventBus.postSticky(new RecordingEvent.Stopped(mCloudItem));
        }
        catch (SoundDataSource2.SoundDataSourceException e) {
            mEventBus.post(new RecordingEvent.Error(mCloudItem, e));
        }
        finally {
            resetState();
        }
    }

    private void resetState() {
        mCloudItem = null;
        mTempRecordingFile = null;
    }
}
