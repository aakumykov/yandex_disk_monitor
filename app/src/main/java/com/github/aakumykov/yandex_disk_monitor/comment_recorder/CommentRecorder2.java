package com.github.aakumykov.yandex_disk_monitor.comment_recorder;

import android.util.Log;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.SoundStateChanger;
import com.github.aakumykov.yandex_disk_monitor.TempFileCreator2;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.io.IOException;

public class CommentRecorder2 {

    private static final String TAG = CommentRecorder2.class.getSimpleName();
    private final AudioRecorder mAudioRecorder;
    private final SoundLocalDataSource2 mSoundLocalDataSource2;
    private final SoundStateChanger mSoundStateChanger;
    private final TempFileCreator2 mTempFileCreator2;
    private final SoundUploadingStarter mSoundUploadingStarter;
    private final EventBus mEventBus;

    private CloudItem mCloudItem;
    private File mTempRecordingFile;


    public CommentRecorder2(AudioRecorder audioRecorder,
                            SoundLocalDataSource2 soundLocalDataSource2,
                            SoundStateChanger soundStateChanger,
                            TempFileCreator2 tempFileCreator2,
                            SoundUploadingStarter soundUploadingStarter,
                            EventBus eventBus
    ) {
        mAudioRecorder = audioRecorder;
        mSoundLocalDataSource2 = soundLocalDataSource2;
        mSoundStateChanger = soundStateChanger;
        mTempFileCreator2 = tempFileCreator2;
        mSoundUploadingStarter = soundUploadingStarter;
        mEventBus = eventBus;
    }

    public void startRecording(CloudItem cloudItem) throws CommentRecorderException {

        if (SoundFileState.UPLOADING_NOW.equals(cloudItem.getSoundFileState()))
            throw new CommentRecorderException("Audio is uploaded now");

        if (mAudioRecorder.isRecordingNow())
            throw new CommentRecorderException("Already recording");

        resetState();

        mCloudItem = cloudItem;

        try {
            mTempRecordingFile = mTempFileCreator2.createTempFileFor(cloudItem);
            mAudioRecorder.startRecording(mTempRecordingFile);
            mEventBus.post(new RecordingEvent.Started(mCloudItem));
        }
        catch (Exception e) {
            mEventBus.post(new RecordingEvent.Error(mCloudItem, e));
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
        }
    }

    public void stopRecording() throws CommentRecorderException {

        if (!mAudioRecorder.isRecordingNow())
            throw new CommentRecorderException("Not recording");

        mAudioRecorder.stopRecording();

        try {
            mSoundLocalDataSource2.putSoundFile(mTempRecordingFile, mCloudItem);
            mSoundStateChanger.setSoundState(mCloudItem, SoundFileState.EXISTS_LOCALLY);
            mSoundUploadingStarter.uploadSoundForItem(mSoundLocalDataSource2.getSoundFile(mCloudItem), mCloudItem);

            mEventBus.postSticky(new RecordingEvent.Stopped(mCloudItem));
        }
        catch (IOException e) {
            mEventBus.post(new RecordingEvent.Error(mCloudItem, e));
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
        }
    }

    private void resetState() {
        mCloudItem = null;
        mTempRecordingFile = null;
    }

    public static class CommentRecorderException extends Exception {
        public CommentRecorderException(String message) {
            super(message);
        }
    }
}
