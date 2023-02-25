package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.sound_player_api.PlayerState;
import com.github.aakumykov.sound_player_api.SoundItem;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.comment_player_service.CommentPlayerService;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageViewBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.image_state.ErrorImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.SuccessImageState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.other.HumorActionGenerator;
import com.github.aakumykov.yandex_disk_monitor.other.SoundFile;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.PageTitleViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.squareup.picasso.Callback;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.Picasso;

import java.io.File;

public class ImageViewFragment extends BasicFragment implements HasCustomTitle, ServiceConnection, HasCustomActions {

    public static final String ITEM_ID = "ITEM_ID";
    private static final String TAG = ImageViewFragment.class.getSimpleName();

    private FragmentImageViewBinding mBinding;
    private ImageViewViewModel mImageViewViewModel;
    private PageTitleViewModel mPageTitleViewModel;

    private CommentPlayer mCommentPlayer;
    private HumorActionGenerator mHumorActionGenerator;


    public static ImageViewFragment create() {
        return new ImageViewFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        prepareLayout(inflater, container);
        prepareViewModels();
        prepareHumorActionsGenerator();

        if (null == savedInstanceState) {
            startLoadingItem();
            startPlayerService();
        }

        return mBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mCommentPlayer = null;
        mBinding = null;
    }


    @Override
    public void onStart() {
        super.onStart();
        bindCommentPlayerService();
    }

    @Override
    public void onStop() {
        super.onStop();
        /* Освобождаю CommentPlayer, не дожидаясь срабатывания onServiceDisconnected(),
        так как в случае уничтожения фрагмента до него не доходит. */
        releaseCommentPlayer();
        unbindCommentPlayerService();
    }


    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
        mCommentPlayer = CommentPlayerService.getFromBinder(binder).getCommentPlayer();
//        mCommentPlayer.getPlayerState().observe(getViewLifecycleOwner(), this::onPlayerStateChanged);
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        releaseCommentPlayer();
    }

    private void onPlayerStateChanged(PlayerState playerState) {

        boolean primaryButtonVisible = false;
        boolean secondaryButtonVisible = false;
        @DrawableRes int iconRes = -1;

        switch (playerState) {
            case IDLE:
            case STOPPED:
                iconRes = R.drawable.ic_player_play;
                primaryButtonVisible = true;
                break;

            case WAITING:
                iconRes = R.drawable.ic_player_waiting;
                primaryButtonVisible = true;
                break;

            case PLAYING:
            case RESUMED:
                iconRes = R.drawable.ic_player_pause;
                primaryButtonVisible = true;
                secondaryButtonVisible = true;
                break;

            case PAUSED:
                iconRes = R.drawable.ic_player_resume;
                primaryButtonVisible = true;
                secondaryButtonVisible = true;
                break;

            case ERROR:
                iconRes = R.drawable.ic_player_error;
                primaryButtonVisible = true;
                break;

            default:
                EnumUtils.throwUnknownValue(playerState);
        }

        changePrimaryPlayerButtonIcon(iconRes);
        changePlayerButtonsVisibility(primaryButtonVisible, secondaryButtonVisible);
    }


    private void startLoadingItem() {
        final Bundle arguments = getArguments();

        if (null == arguments)
            throw new IllegalArgumentException("Fragment arguments is null");

        final String itemId = arguments.getString(ITEM_ID);
        if (null == itemId) {
            showToast(R.string.error_there_is_no_item_id);
            return;
        }

        mImageViewViewModel.startWork(itemId);
    }

    private void prepareLayout(LayoutInflater inflater, ViewGroup container) {
        mBinding = FragmentImageViewBinding.inflate(inflater, container, false);
        mBinding.primaryPlayerButton.setOnClickListener(v -> onPlayerPlayPauseClicked());
        mBinding.secondaryPlayerButton.setOnClickListener(v -> onPlayerStopClicked());
    }

    private void prepareHumorActionsGenerator() {
        mHumorActionGenerator = new HumorActionGenerator(requireContext());
    }

    private void prepareViewModels() {
        prepareImageViewViewModel();
        preparePageTitleViewModel();
    }

    private void prepareImageViewViewModel() {
        mImageViewViewModel = new ViewModelProvider(this, daggerViewModelsFactory()).get(ImageViewViewModel.class);

        mImageViewViewModel.getImageState().observe(getViewLifecycleOwner(), this::onImageStateChanged);
        mImageViewViewModel.getSoundFileState().observe(getViewLifecycleOwner(), this::onSoundFileStateChanged);
        mImageViewViewModel.getToastLiveData().observe(getViewLifecycleOwner(), this::onNewToast);
    }

    private void preparePageTitleViewModel() {
        mPageTitleViewModel = DaggerViewModelsHelper.get(requireActivity(), PageTitleViewModel.class);
    }

    private void onNewToast(TextMessage textMessage) {
        showToast(textMessage.getText(requireContext()));
    }

    private void onImageStateChanged(AbstractState abstractState) {

        final OpState imageState = abstractState.getOpState();

        switch (imageState) {
            case IDLE:
                hideImageError();

                showImageErrorIcon(R.drawable.ic_poker_face);
                showImageErrorMessage(R.string.FRAGMENT_VIEW_nothing_happens);
                showImageActionButton(R.string.FRAGMENT_VIEW_do_anything,
                        R.drawable.ic_humor_action,
                        this::showHumorActionToast);
                break;

            case BUSY:
                hideImageError();

                showImageProgressBar();
                break;

            case SUCCESS:
                hideImageProgressBar();
                hideImageError();

                showImage((SuccessImageState) abstractState);
                setPageTitle((SuccessImageState) abstractState);
                break;

            case ERROR:
                hideImageProgressBar();

                showImageError((ErrorImageState) abstractState);
                break;

            default:
                EnumUtils.throwUnknownValue(abstractState);
        }
    }

    private void setPageTitle(SuccessImageState successImageState) {
        mPageTitleViewModel.setPageTitle(successImageState.getFileName());
    }

    private void showImageError(ErrorImageState errorImageState) {
        showImageErrorIcon(R.drawable.ic_image_view_image_error);
        showImageErrorMessage(errorImageState.getErrorMessage());
        showImageActionButton(R.string.try_again, R.drawable.ic_refresh, () -> mImageViewViewModel.reloadItem());
    }

    private void showImageErrorMessage(TextMessage textMessage) {
        showImageErrorMessage(
                getString(R.string.error_loading_image,
                        textMessage.getText(requireContext())
                )
        );
    }

    private void showImageError(@NonNull String errorMsg,
                                @StringRes int buttonTextRes,
                                @DrawableRes int buttonIconRes,
                                @NonNull Runnable buttonClickAction) {
        showImageErrorIcon(R.drawable.ic_image_view_image_error);
        showImageErrorMessage(errorMsg);
        showImageActionButton(buttonTextRes, buttonIconRes, buttonClickAction);
    }

    private void hideImageError() {
        hideImageErrorIcon();
        hideImageErrorMessage();
        hideImageActionButton();
    }


    private void showImage(SuccessImageState successImageState) {

        final String filePath = successImageState.getFilePath();

        // FIXME: костыль. Почему-то при первом открытии ещё не загруженной картинки приходит null
        if (null == filePath) {
            showToast("filePath == null");
            return;
        }

        final File imageFile = new File(filePath);

        Picasso.get().load(imageFile)
                .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                .into(mBinding.imageView, new Callback() {
                    @Override
                    public void onSuccess() {
                        mBinding.imageView.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onError(Exception e) {
                        mBinding.imageView.setVisibility(View.GONE);

                        showImageError(getString(R.string.error_displaying_image, ExceptionUtils.getErrorMessage(e)),
                                R.string.try_again,
                                R.drawable.ic_refresh,
                                () -> mImageViewViewModel.reloadItem());
                    }
                });
    }


    private void showImageProgressBar() {
        mBinding.imageProgressBar.setVisibility(View.VISIBLE);
    }

    private void hideImageProgressBar() {
        mBinding.imageProgressBar.setVisibility(View.GONE);
    }


    private void showImageActionButton(@StringRes int textStringRes,
                                       @DrawableRes int buttonIconRes,
                                       @NonNull Runnable action) {
        mBinding.imageActionButton.setText(textStringRes);
        mBinding.imageActionButton.setIconResource(buttonIconRes);
        mBinding.imageActionButton.setOnClickListener(v -> action.run());
        mBinding.imageActionButton.setVisibility(View.VISIBLE);
    }

    private void hideImageActionButton() {
        mBinding.imageActionButton.setText(null);
        mBinding.imageActionButton.setOnClickListener(null);
        mBinding.imageActionButton.setVisibility(View.GONE);
    }


    private void showImageErrorMessage(@StringRes int strRes) {
        showImageErrorMessage(getString(strRes));
    }

    private void showImageErrorMessage(String text) {
        mBinding.imageErrorMessage.setText(text);
        mBinding.imageErrorMessage.setVisibility(View.VISIBLE);
    }

    private void hideImageErrorMessage() {
        mBinding.imageErrorMessage.setText(null);
        mBinding.imageErrorMessage.setVisibility(View.GONE);
    }

    private void showHumorActionToast() {
        showToast(mHumorActionGenerator.getRandomMessage());
    }

    private void showImageErrorIcon(@DrawableRes int drawableRes) {
        mBinding.imageErrorIcon.setImageResource(drawableRes);
        mBinding.imageErrorIcon.setVisibility(View.VISIBLE);
    }

    private void hideImageErrorIcon() {
        mBinding.imageErrorIcon.setImageDrawable(null);
        mBinding.imageErrorIcon.setVisibility(View.GONE);
    }


    @Override
    public String getTitle() {
        return getString(R.string.FRAGMENT_VIEW_page_title);
    }


    private void onPlayerPlayPauseClicked() {
        if (mCommentPlayer.isPlaying()) {
            mCommentPlayer.pause();
        }
        else if (mCommentPlayer.isPaused()) {
            mCommentPlayer.resume();
        }
        else {
            mCommentPlayer.play(mImageViewViewModel.getCurrentItem());
        }
    }

    private void onPlayerStopClicked() {
        mCommentPlayer.stop();
    }


    private void onSoundFileStateChanged(SoundFileState soundFileState) {

        boolean primaryButtonVisible = true;
        boolean secondaryButtonVisible = false;
        @DrawableRes int primaryIcon = -1;

        switch (soundFileState) {
            case UNKNOWN:
                primaryIcon = R.drawable.ic_image_view_player_unknown;
                break;

            case CHECKING_NOW:
                primaryIcon = R.drawable.ic_player_waiting;
                break;

            case CHECKING_ERROR:
            case UPLOADING_ERROR:
            case DOWNLOADING_ERROR:
            case PLAYING_ERROR:
                // TODO: отображать суть ошибки
                primaryIcon = R.drawable.ic_player_error;
                break;

            case RECORDING_NOW:
                primaryIcon = R.drawable.ic_image_view_sound_state_recording_now;
                break;

            case DOWNLOADING_NOW:
                primaryIcon = R.drawable.ic_image_view_sound_state_downloading;
                break;

            case UPLOADING_NOW:
                primaryIcon = R.drawable.ic_image_view_sound_state_uploading;
                break;

            case EXISTS_REMOTELY:
                primaryIcon = R.drawable.ic_image_view_sound_state_exists_remotely;
                break;

            case NOT_EXISTS_REMOTELY:
            case NOT_EXISTS_LOCALLY:
                primaryButtonVisible = false;
                secondaryButtonVisible = false;
                break;

            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
            case STOPPED:
                primaryIcon = R.drawable.ic_player_play;
                secondaryButtonVisible = false;
                break;

            case PLAYING:
                primaryIcon = R.drawable.ic_player_pause;
                secondaryButtonVisible = true;
                break;

            case PAUSED:
                primaryIcon = R.drawable.ic_player_resume;
                secondaryButtonVisible = true;
                break;

            default:
                EnumUtils.throwUnknownValue(soundFileState);
        }

        changePrimaryPlayerButtonIcon(primaryIcon);
        changePlayerButtonsVisibility(primaryButtonVisible, secondaryButtonVisible);
    }


    @Nullable
    private SoundItem soundItemFromCloudItem() {

        SoundLocalDataSource soundLocalDataSource = App.getAppComponentStatic().getSoundLocalDataSource();

        final CloudItem cloudItem = mImageViewViewModel.getCurrentItem();
        if (null == cloudItem) {
            Log.e(TAG, "Current CloudItem from ViewModel is null.");
            return null;
        }

        return new SoundFile(
                    cloudItem.id,
                    cloudItem.name,
                    soundLocalDataSource.getSoundFile(cloudItem.id)
        );
    }

    @Override
    public CustomMenuAction[] getCustomActions() {
        return new CustomMenuAction[] {
                new CustomMenuAction(
                        R.id.actionRefresh,
                        R.drawable.ic_refresh,
                        R.string.MENU_ITEM_refresh,
                        true,
                        () -> {
//                            mCommentPlayer.stop();
                            mImageViewViewModel.reloadItem();
                        }
                )/*,
                new CustomMenuAction(
                        R.id.actionProbe,
                        R.drawable.ic_probe,
                        R.string.MENU_ITEM_probe,
                        true,
                        () -> mImageViewViewModel.probe()
                )*/
        };
    }



    private void changePrimaryPlayerButtonIcon(@DrawableRes int drawableRes) {
        mBinding.primaryPlayerButton.setImageResource(drawableRes);
    }

    private void changePlayerButtonsVisibility(boolean primaryButtonVisible, boolean secondaryButtonVisible) {
        if (primaryButtonVisible)
            showPrimaryPlayerButton();
        else
            hidePrimaryPlayerButton();

        if (secondaryButtonVisible)
            showSecondaryPlayerButton();
        else
            hideSecondaryPlayerButton();
    }


    private void showPrimaryPlayerButton() {
        mBinding.primaryPlayerButton.animate()
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .scaleX(1f).scaleY(1f)
                .setDuration(200)
                .start();
    }

    private void hidePrimaryPlayerButton() {
        mBinding.primaryPlayerButton.animate()
                .scaleX(0f).scaleY(0f)
                .setDuration(400)
                .start();
    }


    private void showSecondaryPlayerButton() {
        mBinding.secondaryPlayerButton.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(200)
                .start();
    }

    private void hideSecondaryPlayerButton() {
        mBinding.secondaryPlayerButton.animate()
                .scaleX(0f).scaleY(0f)
                .setDuration(400)
                .start();
    }

    private void releaseCommentPlayer() {
//        mCommentPlayer.getPlayerState().removeObserver(this::onPlayerStateChanged);
//        mCommentPlayer.unsetSoundPlayer();
    }

    private void bindCommentPlayerService() {
        requireContext().bindService(serviceIntent(), this, 0);
    }

    private void unbindCommentPlayerService() {
        requireContext().unbindService(this);
    }

    private void startPlayerService() {
        requireContext().startService(serviceIntent());
    }

    private Intent serviceIntent() {
        return CommentPlayerService.intent(requireContext());
    }
}
