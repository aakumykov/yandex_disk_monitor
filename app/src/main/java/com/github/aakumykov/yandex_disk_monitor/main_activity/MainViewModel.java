package com.github.aakumykov.yandex_disk_monitor.main_activity;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicViewModel;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.DirItem;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.FileItem;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.list_items.ListItem;
import com.github.aakumykov.yandex_disk_monitor.yandex_api.WebApi;
import com.yandex.disk.rest.json.Resource;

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
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();
    private final MutableLiveData<List<ListItem>> mListMutableLiveData = new MutableLiveData<>();


    @Override
    protected void onCleared() {
        super.onCleared();
        mCompositeDisposable.dispose();
    }


    public LiveData<List<ListItem>> getList() {
        return mListMutableLiveData;
    }

    public void startWork() {
        loadList();
    }

    private void loadList() {
        mCompositeDisposable.add(
            getWebApi().getPublicResourceInfo("https://disk.yandex.ru/d/4OohquFasKZBE")

                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())

                    .doOnSubscribe(disposable -> setProgressPageState())
                    .doOnSuccess(resource -> setIdlePageState())

                    .subscribeWith(new DisposableSingleObserver<Resource>() {
                        @Override
                        public void onSuccess(Resource resource) {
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
                        if (resource.isDir())
                            return new DirItem(name);
                        else
                            return new FileItem(name);
                    }
                })
                .collect(Collectors.toList());
    }

    private WebApi getWebApi() {

        OkHttpClient.Builder okHttpClientBuilder = new OkHttpClient.Builder()
                .addInterceptor(getInterceptor());

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://cloud-api.yandex.net/v1/disk/")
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
        loadList();
    }
}
