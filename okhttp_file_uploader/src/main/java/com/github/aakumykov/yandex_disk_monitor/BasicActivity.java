package com.github.aakumykov.yandex_disk_monitor;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityUploaderBinding;
import com.github.aakumykov.yandex_disk_monitor.msg.AlertMsg;
import com.github.aakumykov.yandex_disk_monitor.msg.ErrorMsg;
import com.github.aakumykov.yandex_disk_monitor.msg.InfoMsg;
import com.github.aakumykov.yandex_disk_monitor.msg.LogMsg;
import com.github.aakumykov.yandex_disk_monitor.msg.WarnMsg;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.ArrayList;
import java.util.List;

public abstract class BasicActivity extends AppCompatActivity {

    private static final String PROGRESS_BAR_TAG = "PROGRESS_BAR";
    protected ActivityUploaderBinding mBinding;
    private final List<LogMsg> mMessageList = new ArrayList<>();
    private StringArrayAdapter mStringArrayAdapter;
    @Nullable private ProgressBar mProgressBar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mBinding = ActivityUploaderBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        mStringArrayAdapter = new StringArrayAdapter(
                this, R.layout.message_list_item, mMessageList);

        mBinding.messageView.setAdapter(mStringArrayAdapter);
    }


    public abstract String tag();


    protected void showToast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }


    protected void showProgressBar() {

        ProgressBar progressBar = mBinding.rootView.findViewWithTag(PROGRESS_BAR_TAG);
        if (null != progressBar) {
            progressBar.setVisibility(View.VISIBLE);
            return;
        }

        mBinding.rootView.addView(createProgressBar(), mBinding.rootView.indexOfChild(mBinding.messageView));
    }

    protected void hideProgressBar() {
        ProgressBar progressBar = mBinding.rootView.findViewWithTag(PROGRESS_BAR_TAG);
        if (null != progressBar)
            progressBar.setVisibility(View.GONE);
    }

    private ProgressBar createProgressBar() {
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        progressBar.setIndeterminate(true);
        progressBar.setTag(PROGRESS_BAR_TAG);
        return progressBar;
    }


    protected void showInfo(String text) {
        showMessage(new InfoMsg(text));
    }

    protected void showAlert(String text) {
        showMessage(new AlertMsg(text));
    }

    protected void showWarning(String text) {
        showMessage(new WarnMsg(text));
    }

    protected void showError(String text) {
        showMessage(new ErrorMsg(text));
    }

    protected void showError(Throwable t) {
        showMessage(new ErrorMsg(ExceptionUtils.getErrorMessage(t)));
    }


    protected void clearScreenLog() {
        mMessageList.clear();
        mStringArrayAdapter.refresh();
    }


    private void showMessage(LogMsg logMsg) {
        mMessageList.add(logMsg);
        mStringArrayAdapter.refresh();
        mBinding.messageView.smoothScrollToPosition(mMessageList.size()-1);
    }
}
