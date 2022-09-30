package com.github.aakumykov.yandex_disk_monitor.basics;

import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

public class BasicActivity extends AppCompatActivity {


    /*private void showIdlePageState() {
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
    }*/


    protected void showToast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    protected void showToast(@StringRes int stringRes) {
        showToast(getString(stringRes));
    }
}
