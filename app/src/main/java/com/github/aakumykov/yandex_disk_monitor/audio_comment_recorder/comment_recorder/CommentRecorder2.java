package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder;

import androidx.annotation.NonNull;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.RecorderEvent2;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.InteractionViewModel;

/**
 * Задача класса - записать аудио-комментарий к предоставленной CloudItem.
 */
public class CommentRecorder2 {

    private final SoundLocalDataSource mSoundLocalDataSource;
    private final SoundRemoteDataSource mSoundRemoteDataSource;
    private final AudioRecorder mAudioRecorder;
    private final InteractionViewModel mInteractionViewModel;

    public CommentRecorder2(SoundLocalDataSource soundLocalDataSource,
                            SoundRemoteDataSource soundRemoteDataSource,
                            AudioRecorder audioRecorder,
                            InteractionViewModel interactionViewModel
    ) {
        mSoundLocalDataSource = soundLocalDataSource;
        mSoundRemoteDataSource = soundRemoteDataSource;
        mAudioRecorder = audioRecorder;
        mInteractionViewModel = interactionViewModel;
    }

    public void startRecordingComment(@NonNull CloudItem cloudItem) {
        mInteractionViewModel.sendRecorderEvent2(RecorderEvent2.STARTED());
    }

    public void finishRecordingComment() {
        mInteractionViewModel.sendRecorderEvent2(RecorderEvent2.FINISHED());
    }
}
