package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.player_service.PlayerService;
import com.github.aakumykov.player_service.PlayerState;
import com.github.aakumykov.player_service.SoundItem;
import com.github.aakumykov.player_service.SoundPlayer;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageViewBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.HumorActionGenerator;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_controllers.ImageController;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.PlayerCmd;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class ImageViewFragment extends BasicFragment implements HasCustomTitle, ServiceConnection {

    public static final String ITEM_ID = "ITEM_ID";
    private static final String TAG = ImageViewFragment.class.getSimpleName();

    private FragmentImageViewBinding mBinding;
    private ImageViewViewModel mViewModel;

    @Nullable private SoundPlayer mSoundPlayer;
    private ImageController mImageDisplayController;


    public static ImageViewFragment create() {
        return new ImageViewFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        prepareLayout(inflater, container);
        prepareViewControllers();
        prepareViewModel();

        startPlayerService();

        if (null == savedInstanceState)
            startLoadingItem();

        return mBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mImageDisplayController.release();
        mBinding = null;
    }


    @Override
    public void onStart() {
        super.onStart();
        requireContext().bindService(PlayerService.getIntent(requireContext()), this, 0);
    }

    @Override
    public void onStop() {
        super.onStop();
        requireContext().unbindService(this);
    }


    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {

        mSoundPlayer = PlayerService.getSoundPlayer(binder);
        mSoundPlayer.getPlayerStateLiveData().observe(getViewLifecycleOwner(), this::onPlayerStateChanged);
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        if (null != mSoundPlayer) {
            mSoundPlayer.getPlayerStateLiveData().removeObserver(this::onPlayerStateChanged);
            mSoundPlayer.release();
            mSoundPlayer = null;
        }
    }


    private void startLoadingItem() {
        Bundle arguments = getArguments();

        if (null == arguments)
            throw new IllegalArgumentException("Fragment arguments is null");

        String itemId = arguments.getString(ITEM_ID);
        if (null == itemId) {
            showToast(R.string.error_there_is_no_item_id);
            return;
        }

        mViewModel.startWork(itemId);
    }

    private void startPlayerService() {
        requireContext().startService(PlayerService.getIntent(requireContext()));
    }


    private void prepareLayout(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        mBinding = FragmentImageViewBinding.inflate(inflater, container, false);
        mBinding.primaryPlayerButton.setOnClickListener(v -> onPlayerPlayPauseClicked());
        mBinding.secondaryPlayerButton.setOnClickListener(v -> onPlayerStopClicked());
    }

    private void prepareViewControllers() {
        mImageDisplayController = new ImageController(requireContext(), mBinding, mViewModel,
                new HumorActionGenerator(requireContext()));
    }


    private void prepareViewModel() {
        mViewModel = new ViewModelProvider(this, daggerViewModelsFactory()).get(ImageViewViewModel.class);

        mViewModel.getImageState().observe(getViewLifecycleOwner(), mImageDisplayController::onImageStateChanged);

        mViewModel.getSoundFileState().observe(getViewLifecycleOwner(), this::onSoundFileStateChanged);

        mViewModel.getPlayerCommands().observe(getViewLifecycleOwner(), this::onNewPlayerCommand);

        mViewModel.getToastsMessages().observe(getViewLifecycleOwner(), this::onNewToastMessage);
    }


    private void onNewToastMessage(TextMessage textMessage) {
        showToast(textMessage.getText(requireContext()));
    }

    @Override
    public String getTitle() {
        return getString(R.string.FRAGMENT_VIEW_page_title);
    }


    private void onPlayerPlayPauseClicked() {

        if (mViewModel.soundExists())
            processClickWithPlayer();
        else
            mViewModel.onLoadSound();
    }

    private void onPlayerStopClicked() {
        if (null == mSoundPlayer)
            return;
        mSoundPlayer.stop();
    }


    private void processClickWithPlayer() {

        if (null == mSoundPlayer)
            return;

        if (mSoundPlayer.isStopped()) {
            playSound();
        }
        else if (mSoundPlayer.isPlaying()) {
            mSoundPlayer.pause();
        }
        else if (mSoundPlayer.isPaused()) {
            mSoundPlayer.resume();
        }
        else {
            playSound();
        }
    }

    private void playSound() {
        if (null != mSoundPlayer)
            mSoundPlayer.play(soundItemFromCloudItem());
    }



    private void onSoundFileStateChanged(SoundFileState soundFileState) {

        @DrawableRes int soundIcon = -1;
        boolean soundViewVisible = true;

        switch (soundFileState) {
            case UNKNOWN:
                soundIcon = R.drawable.ic_image_view_player_unknown;
                break;

            case CHECKING_NOW:
                soundIcon = R.drawable.ic_player_waiting;
                break;

            case CHECKING_ERROR:
            case UPLOADING_ERROR:
            case DOWNLOADING_ERROR:
                soundIcon = R.drawable.ic_player_error;
                break;

            case DOWNLOADING_NOW:
                soundIcon = R.drawable.ic_image_view_sound_state_downloading;
                break;

            case UPLOADING_NOW:
                soundIcon = R.drawable.ic_image_view_sound_state_uploading;
                break;

            case EXISTS_REMOTELY:
                soundIcon = R.drawable.ic_image_view_sound_state_exists_remotely;
                break;

            case NOT_EXISTS_REMOTELY:
            case NOT_EXISTS_LOCALLY:
                soundViewVisible = false;
                break;

            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
                // Использовать статус плеера.
                // FIXME: если убрать это назначение, падает с ошибкой "неизвестный ресурс"
                soundIcon = R.drawable.ic_player_play;
//                playSound();
                break;

            default:
                EnumUtils.throwUnknownValue(soundFileState);
        }

        if (soundViewVisible) {
            mBinding.primaryPlayerButton.setImageResource(soundIcon);
            mBinding.primaryPlayerButton.setVisibility(View.VISIBLE);
        }
        else
            mBinding.primaryPlayerButton.setVisibility(View.GONE);
    }

    private void onPlayerStateChanged(PlayerState playerState) {

        final PlayerState.Mode mode = playerState.getMode();

        switch (mode) {

            case IDLE:
                Log.d(TAG, "");
                break;

            case WAITING:
//                showPlayerWaiting();
                break;

            case STOPPED:
                showPlayerStopped();
                break;

            case PLAYING:
                showPlayerPlaying(playerState);
                break;

            case PAUSED:
                showPlayerPaused((PlayerState.Paused) playerState);
                break;

            case RESUMED:
                showPlayerPlaying(playerState);
                break;

            case ERROR:
                showPlayerError((PlayerState.Error) playerState);
                break;

            default:
                EnumUtils.throwUnknownValue(mode);
        }
    }

    private void showPlayerWaiting() {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_waiting);
    }


    private void showPlayerStopped() {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_play);
        hideSecondaryPlayerButton();
    }

    private void showPlayerPlaying(PlayerState playerState) {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_pause);
        showSecondaryPlayerButton();
    }

    private void showPlayerPaused(PlayerState.Paused pausedPlayerState) {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_resume);
        showSecondaryPlayerButton();
    }

    private void showPlayerError(PlayerState.Error errorPlayerState) {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_error);
        showToast(ExceptionUtils.getErrorMessage(errorPlayerState.getError()));
    }


    private void showSecondaryPlayerButton() {
//        mBinding.secondaryPlayerButton.setVisibility(View.VISIBLE);
        mBinding.secondaryPlayerButton.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(200)
                .start();
    }

    private void hideSecondaryPlayerButton() {
//        mBinding.secondaryPlayerButton.setVisibility(View.GONE);
        mBinding.secondaryPlayerButton.animate()
                .scaleX(0f).scaleY(0f)
                .setDuration(400)
                .start();
    }


    private void onNewPlayerCommand(PlayerCmd playerCmd) {

        if (null == mSoundPlayer) {
            Log.e(TAG, "Sound player is null");
            return;
        }

        switch (playerCmd) {
            case PLAY:
                mSoundPlayer.play(soundItemFromCloudItem());
                break;

            case PAUSE:
                mSoundPlayer.pause();
                break;

            case RESUME:
                mSoundPlayer.resume();
                break;

            case STOP:
                mSoundPlayer.stop();
                break;

            default:
                EnumUtils.throwUnknownValue(playerCmd);
        }
    }

    @Nullable
    private SoundItem soundItemFromCloudItem() {

        SoundLocalDataSource soundLocalDataSource = new SoundLocalDataSource(requireContext());

        final CloudItem cloudItem = mViewModel.getCurrentItem();
        if (null == cloudItem) {
            Log.e(TAG, "Current CloudItem from ViewModel is null.");
            return null;
        }

        return new SoundItem(
                    cloudItem.id,
                    cloudItem.name,
                    soundLocalDataSource.getSoundFile(cloudItem.id)
        );
    }
}
