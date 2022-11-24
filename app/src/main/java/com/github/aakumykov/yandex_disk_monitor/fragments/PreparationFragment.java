package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.dagger2.AppComponent;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentPreparationBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.preparation.PreparationViewModel;

public class PreparationFragment extends Fragment implements HasCustomTitle {

    private static final String TAG = PreparationFragment.class.getSimpleName();
    private PreparationViewModel mViewModel;
    private FragmentPreparationBinding mBinding;

    public static PreparationFragment create() {
        return new PreparationFragment();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        prepareViewModel();
        subscribeToViewModel();

        if (null == savedInstanceState)
            mViewModel.startWork();

        return prepareLayout(container);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }

    @Override
    public String getTitle() {
        return getString(R.string.PREPARATION_FRAGMENT_page_title);
    }


    private void prepareViewModel() {
        mViewModel = new ViewModelProvider(requireActivity(), appComponent().getViewModelsFactory())
                .get(PreparationViewModel.class);
    }

    private void subscribeToViewModel() {
        mViewModel.getOperationStateLiveData().observe(getViewLifecycleOwner(), this::onOperationStateChanged);
        mViewModel.getProgressMessageLiveDate().observe(getViewLifecycleOwner(), this::onProgressMessageChanged);
        mViewModel.getErrorMessageLiveDate().observe(getViewLifecycleOwner(), this::onErrorMessageChanged);
    }

    private View prepareLayout(@Nullable ViewGroup container) {
        mBinding = FragmentPreparationBinding.inflate(getLayoutInflater(), container, false);

        mBinding.continueButton.setOnClickListener(v -> {
            ((Navigator) requireActivity()).goToMainScreen(true);
        });

        mBinding.exitButton.setOnClickListener(v -> {
            ((Navigator) requireActivity()).exitApp();
        });

        return mBinding.getRoot();
    }


    private void onOperationStateChanged(OpState opState) {
        switch (opState) {
            case IDLE:
            case SUCCESS:
                hideProgressMessage();
                hideErrorMessage();

                hideProgressBar();

                hideRetryButton();
                hideExitButton();

                showSuccessMessage();
                showContinueButton();
                break;

            case BUSY:
                hideRetryButton();
                hideExitButton();

                showProgressBar();
                break;

            case ERROR:
                hideProgressBar();

                showRetryButton();
                showExitButton();
                break;

            default:
                EnumUtils.throwUnknownValue(opState);
        }
    }

    private void showExitButton() {
        mBinding.exitButton.setVisibility(View.VISIBLE);
    }

    private void hideExitButton() {
        mBinding.exitButton.setVisibility(View.GONE);
    }

    private void showRetryButton() {
        mBinding.retryButton.setVisibility(View.VISIBLE);
    }

    private void hideRetryButton() {
        mBinding.retryButton.setVisibility(View.GONE);
    }

    private void showSuccessMessage() {
        mBinding.messageView.setText(R.string.PREPARATION_FRAGMENT_preparation_success);
        mBinding.messageView.setVisibility(View.VISIBLE);
    }

    private void showContinueButton() {
        mBinding.continueButton.setVisibility(View.VISIBLE);
    }

    private void onProgressMessageChanged(TextMessage textMessage) {
        showProgressMessage(textMessage.getText(requireContext()));
    }

    private void onErrorMessageChanged(TextMessage textMessage) {
        showErrorMessage(textMessage.getText(requireContext()));
    }


    private void showProgressMessage(String text) {
        mBinding.messageView.setText(text);
        mBinding.messageView.setVisibility(View.VISIBLE);
    }

    private void hideProgressMessage() {
        mBinding.messageView.setVisibility(View.GONE);
    }

    private void showErrorMessage(String text) {
        mBinding.errorView.setText(text);
        mBinding.errorView.setVisibility(View.VISIBLE);
    }

    private void hideErrorMessage() {
        mBinding.errorView.setText("");
        mBinding.errorView.setVisibility(View.GONE);
    }

    private void showProgressBar() {
        mBinding.progressBar.setVisibility(View.VISIBLE);
    }

    private void hideProgressBar() {
        mBinding.progressBar.setVisibility(View.GONE);
    }


    private AppComponent appComponent() {
        return ((App) requireActivity().getApplication()).getAppComponent();
    }

}
