package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder;

import androidx.annotation.NonNull;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.RecorderEvent2;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.RecorderInteractionViewModel;

/**
 * Задача класса - записать аудио-комментарий к предоставленной CloudItem.
 */
public class CommentRecorder2 {

    private final SoundLocalDataSource mSoundLocalDataSource;
    private final SoundRemoteDataSource mSoundRemoteDataSource;
    private final AudioRecorder mAudioRecorder;
    private final RecorderInteractionViewModel mRecorderInteractionViewModel;

    public CommentRecorder2(SoundLocalDataSource soundLocalDataSource,
                            SoundRemoteDataSource soundRemoteDataSource,
                            AudioRecorder audioRecorder,
                            RecorderInteractionViewModel recorderInteractionViewModel
    ) {
        mSoundLocalDataSource = soundLocalDataSource;
        mSoundRemoteDataSource = soundRemoteDataSource;
        mAudioRecorder = audioRecorder;
        mRecorderInteractionViewModel = recorderInteractionViewModel;
    }

    public void startRecordingComment(@NonNull CloudItem cloudItem) {
        mRecorderInteractionViewModel.sendRecorderEvent2(RecorderEvent2.STARTED());
    }

    public void finishRecordingComment() {
        mRecorderInteractionViewModel.sendRecorderEvent2(RecorderEvent2.FINISHED());
    }
}
