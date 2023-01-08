package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder;

import androidx.annotation.NonNull;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.RecorderEvent2;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import org.greenrobot.eventbus.EventBus;

/**
 * Задача класса - записать аудио-комментарий к предоставленной CloudItem.
 */
public class CommentRecorder2 {

    private static final String TAG = CommentRecorder2.class.getSimpleName();
    private final SoundLocalDataSource mSoundLocalDataSource;
    private final SoundRemoteDataSource mSoundRemoteDataSource;
    private final AudioRecorder mAudioRecorder;
    private final EventBus mEventBus = EventBus.getDefault();

    public CommentRecorder2(SoundLocalDataSource soundLocalDataSource,
                            SoundRemoteDataSource soundRemoteDataSource,
                            AudioRecorder audioRecorder
    ) {
        mSoundLocalDataSource = soundLocalDataSource;
        mSoundRemoteDataSource = soundRemoteDataSource;
        mAudioRecorder = audioRecorder;
    }

    public void startRecordingComment(@NonNull CloudItem cloudItem) {
        /*if (mAudioRecorder.isRecordingNow()) {
            Log.w(TAG, "Запись уже идёт.");
            return;
        }*/
        postEvent(RecorderEvent2.STARTED());
    }

    public void finishRecordingComment() {
        /*if (!mAudioRecorder.isRecordingNow()) {
            Log.w(TAG, "Запись неактивна.");
            return;
        }*/
        postEvent(RecorderEvent2.FINISHED());
    }


    private void postEvent(RecorderEvent2 recorderEvent) {
        mEventBus.postSticky(recorderEvent);
    }
}
