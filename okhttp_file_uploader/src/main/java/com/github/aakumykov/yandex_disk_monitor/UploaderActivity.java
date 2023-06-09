package com.github.aakumykov.yandex_disk_monitor;

import android.Manifest;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.github.aakumykov.yandex_auth_helper.YandexAuthHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Link;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import io.reactivex.Completable;
import io.reactivex.CompletableEmitter;
import io.reactivex.CompletableObserver;
import io.reactivex.CompletableOnSubscribe;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import permissions.dispatcher.NeedsPermission;
import permissions.dispatcher.RuntimePermissions;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@RuntimePermissions
public class UploaderActivity extends BasicActivity implements YandexAuthHelper.Callbacks {

    private static final String TAG = UploaderActivity.class.getSimpleName();
    private static final String MIME_TYPE = "image/*";
    private static final int CODE_OPEN_FILE = 10;
    private static final int CODE_YANDEX_AUTH = 20;
    private static final String YANDEX_AUTH_TOKEN = "YANDEX_AUTH_TOKEN";
    private static final MediaType MEDIA_TYPE_OCTET_STREAM = MediaType.get("application/octet-stream");
    @Nullable private YandexAuthHelper mYandexAuthHelper;
    @Nullable private String mYandexAuthToken;
    @Nullable String mFileUploadLink;
    @Nullable Uri mPickedFileUri;
    @Nullable private Call mFileUploadingCall;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mBinding.authButton.setOnClickListener(v -> startAuthInYandex());
        mBinding.pickFileButton.setOnClickListener(v -> selectFile());
        mBinding.startUploadingButton.setOnClickListener(v -> uploadFile());
        mBinding.cancelUploadingButton.setOnClickListener(v -> {
            if (null != mFileUploadingCall) {
                mFileUploadingCall.cancel();
                mFileUploadingCall = null;
                showInfo("Отправка отменена");
            }
        });
        mBinding.clearButton.setOnClickListener(v -> {
            clearImage();
            clearScreenLog();
        });

        restoreAuthToken();
        updateAuthButton();

        final Intent intent = getIntent();
        if (!Intent.ACTION_MAIN.equals(intent.getAction()))
            processInputIntent(intent);
    }

    private void uploadFile() {
        Completable.create(new CompletableOnSubscribe() {
            @Override
            public void subscribe(CompletableEmitter emitter) throws Exception {
                final String uploadLink = getFileUploadingLink();
                uploadPickedFile(uploadLink);
            }
        })
        .subscribeOn(Schedulers.io())
        .observeOn(AndroidSchedulers.mainThread())
        .subscribe(new CompletableObserver() {
            @Override
            public void onSubscribe(Disposable d) {
                showProgressBar();
            }

            @Override
            public void onComplete() {
                hideProgressBar();
                showInfo("Успешно завершено");
            }

            @Override
            public void onError(Throwable e) {
                hideProgressBar();
                showError(e);
                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            }
        });
    }

    private void updateAuthButton() {
        mBinding.authButton.setText(getString((null != mYandexAuthToken) ?
                R.string.BUTTON_yandex_auth_yes : R.string.BUTTON_yandex_auth_no));
    }

    private String getFileUploadingLink() throws IOException, IllegalStateException {

        Response<Link> response = getWebApi()
                .getLinkForFileUpload(mYandexAuthToken, "uploads", true)
                .execute();

        if (!response.isSuccessful())
            throw new IllegalStateException(response.code() + ": " + response.message());

        final Link link = response.body();
        if (null == link)
            throw new IllegalStateException("Полученный объект Link == null");

        final String href = link.getHref();
        if (TextUtils.isEmpty(href.trim()))
            throw new IllegalStateException("Получена пустая ссылка.");

        return href;
    }

    private void uploadPickedFile(@NonNull String serverUrl) throws IOException {

        if (null == mPickedFileUri) {
            showError("Не выбран файл");
            return;
        }

        final File file = new File(mPickedFileUri.getPath());

        OkHttpClient client = new OkHttpClient();

        RequestBody body = RequestBody.create(MEDIA_TYPE_OCTET_STREAM, file);

        Request request = new Request.Builder()
                .url(serverUrl)
                .put(body)
                .build();

        mFileUploadingCall = client.newCall(request);

        okhttp3.Response response = mFileUploadingCall.execute();

        final ResponseBody responseBody = response.body();
        if (null == responseBody)
            throw new IllegalStateException("Тело ответа == null");

        final String respBodyString = responseBody.string();
        Log.d(TAG, "uploadPickedFile(), respBodyString: "+respBodyString);
    }


    private void startAuthInYandex() {
        if (null == mYandexAuthHelper)
            mYandexAuthHelper = new YandexAuthHelper(this, CODE_YANDEX_AUTH, this);
        mYandexAuthHelper.beginAuthorization();
    }

    private void clearImage() {
        mBinding.imageView.setImageBitmap(null);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        UploaderActivityPermissionsDispatcher.onRequestPermissionsResult(this, requestCode, grantResults);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (CODE_OPEN_FILE == requestCode)
            processPickedFile(resultCode, data);
        else if (CODE_YANDEX_AUTH == requestCode)
            processYandexAuth(requestCode, resultCode, data);
    }

    private void processYandexAuth(int requestCode, int resultCode, Intent data) {
        mYandexAuthHelper.processAuthResult(requestCode, resultCode, data);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        processInputIntent(intent);
    }

    @Override
    public String tag() {
        return TAG;
    }


    public void selectFile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
            UploaderActivityPermissionsDispatcher.selectFileOldWithPermissionCheck(this);
        else
            UploaderActivityPermissionsDispatcher.selectFileNewWithPermissionCheck(this);
    }

    @NeedsPermission({android.Manifest.permission.READ_EXTERNAL_STORAGE})
    void selectFileOld() {
        openFileSelectionDialog();
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @NeedsPermission({Manifest.permission.READ_MEDIA_IMAGES})
    void selectFileNew() {
        openFileSelectionDialog();
    }


    private void openFileSelectionDialog() {
        Intent intent = new Intent();
        intent.setAction(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType(MIME_TYPE);
        startActivityForResult(intent, CODE_OPEN_FILE);
    }


    private void processPickedFile(int resultCode, @Nullable Intent data) {

        if (RESULT_OK != resultCode) {
            showError("Ошибка открытия файла");
            return;
        }

        processInputIntent(data);
    }

    private void processInputIntent(@Nullable Intent data) {

        if (null == data) {
            showError("Intent is null");
            return;
        }

        mPickedFileUri = IntentUriExtractor.getUri(data, TAG);
        if (null == mPickedFileUri) {
            showError("Uri файла из Intent-а == null");
            return;
        }

        displayPickedImage(mPickedFileUri);
        showInfo("Файл выбран: "+mPickedFileUri.toString());
    }

    private void displayPickedImage(Uri fileUri) {

        /*try (ParcelFileDescriptor parcelFileDescriptor = getContentResolver().openFileDescriptor(fileUri, "r")) {
            FileInputStream fileInputStream = new FileInputStream(parcelFileDescriptor.getFileDescriptor());
            final Bitmap bitmap = BitmapFactory.decodeStream(fileInputStream);
            mViewBinding.imageView.setImageBitmap(bitmap);
        }
        catch (IOException e) {
            showError(e);
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
        }*/

        try (InputStream inputStream = getContentResolver().openInputStream(fileUri)) {
            final Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            mBinding.imageView.setImageBitmap(bitmap);
        }
        catch (IOException e) {
            showError(e);
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
        }
    }

    @Override
    public void onYandexAuthSuccess(@NonNull String authToken) {
        Log.d(TAG, "onYandexAuthSuccess() called with: authToken = [" + authToken + "]");
        mYandexAuthToken = authToken;
        storeAuthToken(authToken);
        updateAuthButton();
        showInfo(authToken);
    }

    @Override
    public void onYandexAuthFailed(@NonNull String errorMsg) {
        showError(errorMsg);
    }


    private YandexDiskApi getWebApi() {

//        OkHttpClient.Builder okHttpClientBuilder = new OkHttpClient.Builder()
//                /*.addInterceptor(chain -> {
//                    Request request = chain.request().newBuilder()
//                            .addHeader("Content-Type", "application/json")
//                            .build();
//                    return chain.proceed(request);
//                })*/;
//
//        Retrofit retrofit = new Retrofit.Builder()
//                .baseUrl("https://cloud-api.yandex.net/v1/disk/")
//                .addConverterFactory(GsonConverterFactory.create())
//                .client(okHttpClientBuilder.build())
//                .build();

        return retrofit().create(YandexDiskApi.class);
    }

    private Retrofit retrofit() {
        return new Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl("https://cloud-api.yandex.net")
                .build();
    }

    private void storeAuthToken(String token) {
        storeString(YANDEX_AUTH_TOKEN, token);
    }

    private void restoreAuthToken() {
        mYandexAuthToken = restoreString(YANDEX_AUTH_TOKEN);
        showInfo("Токен авторизации в Яндекс: "+mYandexAuthToken);
        Log.d(TAG, "Токен авторизации в Яндекс восстановлен: "+mYandexAuthToken);
    }

    private void storeString(@NonNull String key, String value) {
        PreferenceManager.getDefaultSharedPreferences(this).edit()
                .putString(key, value).apply();
    }

    @Nullable
    private String restoreString(@NonNull String key) {
        return PreferenceManager.getDefaultSharedPreferences(this).getString(key, null);
    }

}