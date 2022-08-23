package com.github.aakumykov.yandex_disk_monitor.main_activity;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.DirItem;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.FileItem;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.ListItem;
import com.github.aakumykov.yandex_disk_monitor.yandex_api.WebApi;
import com.yandex.disk.rest.json.Resource;
import com.yandex.disk.rest.util.ResourcePath;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainViewModel extends BasicViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();
    private static final String BASE_URL = "https://cloud-api.yandex.net/v1/disk/";
    private static final String DIR_SEPARATOR = "/";
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final MutableLiveData<List<ListItem>> mListMutableLiveData = new MutableLiveData<>();
    @Nullable private String mCurrentResourceKeyOrURL;
    @Nullable private String mCurrentPath;


    @Override
    protected void onCleared() {
        super.onCleared();
        mCompositeDisposable.dispose();
    }


    public LiveData<List<ListItem>> getList() {
        return mListMutableLiveData;
    }

    public void startWork(String publicResourceKeyOrURL) {
        loadList(publicResourceKeyOrURL, null);
    }

    private void loadList(String publicResourceKeyOrURL, @Nullable String path) {

        mCompositeDisposable.add(

            getWebApi().getPublicResourceInfo(publicResourceKeyOrURL, path)

                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())

                    .doOnSubscribe(disposable -> {
                        if (null == path)
                            setProgressPageState(R.string.opening_initial_dir);
                        else
                            setProgressPageState(R.string.opening_dir, path);
                    })

                    .doOnSuccess(resource -> setIdlePageState())

                    .subscribeWith(new DisposableSingleObserver<Resource>() {
                        @Override
                        public void onSuccess(Resource resource) {
                            mCurrentResourceKeyOrURL = publicResourceKeyOrURL;
                            mCurrentPath = path;
                            mListMutableLiveData.postValue(resource2listItems(resource));
                        }

                        @Override
                        public void onError(Throwable e) {
                            setErrorPageState(e);
                        }
                    })
        );
    }

    private List<ListItem> resource2listItems(Resource resource) {
        return resource.getResourceList().getItems()
                .stream()
                .map(new Function<Resource, ListItem>() {
                    @Override
                    public ListItem apply(Resource resource) {
                        String name = resource.getName();

                        ListItem listItem = (resource.isDir()) ? new DirItem(name) : new FileItem(name);

                        ResourcePath resourcePath = resource.getPath();
                        ResourcePath origResPath = resource.getOriginPath();

                        listItem.setPath(resource.getPath().getPath());

                        return listItem;
                    }
                })
                .collect(Collectors.toList());
    }

    private WebApi getWebApi() {

        OkHttpClient.Builder okHttpClientBuilder = new OkHttpClient.Builder()
                .addInterceptor(getInterceptor());

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(okHttpClientBuilder.build())
                .build();

        return retrofit.create(WebApi.class);
    }

    private Interceptor getInterceptor() {
        return chain -> {
            Request request = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")
                    .build();
            return chain.proceed(request);
        };
    }

    public void refreshList() {
        if (null != mCurrentResourceKeyOrURL)
        loadList(mCurrentResourceKeyOrURL, null);
    }

    public void onItemClicked(ListItem listItem) {
        if (listItem.isDir())
            openDir(listItem.getPath());
    }

    private void openDir(String path) {
        loadList(mCurrentResourceKeyOrURL, path);
    }
}
