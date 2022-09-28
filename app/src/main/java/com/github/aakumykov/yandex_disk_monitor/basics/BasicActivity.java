package com.github.aakumykov.yandex_disk_monitor.basics;

import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.ErrorPageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.PageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.ProgressPageState;

public class BasicActivity extends AppCompatActivity {

    protected void onNewPageState(PageState pageState) {
        switch (pageState.mode) {
            case IDLE:
                showIdlePageState();
                break;
            case PROGRESS:
                showProgressPageState((ProgressPageState) pageState);
                break;
            case ERROR:
                showErrorPageState((ErrorPageState) pageState);
                break;
            default:
                throw new IllegalArgumentException("Неизвестное значение: "+pageState.mode);
        }
    }


    private void showIdlePageState() {
        hideProgressBar();
        hideProgressMessage();
        hideError();
    }

    private void showProgressPageState(ProgressPageState progressPageState) {
        showProgressBar();
        showProgressMessage(progressPageState);
        hideError();
    }

    private void showErrorPageState(ErrorPageState errorPageState) {
        hideProgressBar();
        hideProgressMessage();
        showError(errorPageState.getMessage());
    }


    private void showProgressBar() {
        showView(R.id.progressBar);
    }

    private void hideProgressBar() {
        hideView(R.id.progressBar);
    }

    private void showProgressMessage(ProgressPageState progressPageState) {
        TextView textView = findViewById(R.id.progressMessage);
        if (null != textView)
            textView.setText(progressPageState.getMessage(this));
        showView(R.id.progressMessage);
    }

    private void hideProgressMessage() {
        hideView(R.id.progressMessage);
    }

    private void showError(String errorMsg) {
        TextView errorView = (TextView) findViewById(R.id.errorView);
        errorView.setText(errorMsg);
        errorView.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        hideView(R.id.errorView);
    }


    private void showView(@IdRes int viewId) {
        View view = findViewById(viewId);
        if (null != view)
            view.setVisibility(View.VISIBLE);
    }

    private void hideView(@IdRes int viewId) {
        View view = findViewById(viewId);
        if (null != view)
            view.setVisibility(View.GONE);
    }


    protected void showToast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    protected void showToast(@StringRes int stringRes) {
        showToast(getString(stringRes));
    }
}
