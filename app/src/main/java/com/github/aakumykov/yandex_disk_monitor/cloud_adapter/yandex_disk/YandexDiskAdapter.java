package com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.main_activity.ImageItem;
import com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.list_items.DirItem;
import com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.list_items.FileItem;
import com.github.aakumykov.yandex_disk_monitor.main_activity.recycler_view.list_items.ListItem;
import com.yandex.disk.rest.json.Link;
import com.yandex.disk.rest.json.Resource;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Задача адаптера: выдавать список файлов облачного каталога, по его id.
 */
public class YandexDiskAdapter {

    private static final String BASE_URL = "https://cloud-api.yandex.net/v1/disk/";

    private static final String ROOT_DIR_PATH = "/";


    @Deprecated
    public Single<List<ListItem>> listRemoteDir(@NonNull String resourceKey,
                                                @Nullable String deeperPath) {

        checkNotNull(resourceKey);

        Single<Resource> resourceSingle = (null != deeperPath) ?
                getWebApi().getPublicResourceInfo(resourceKey, deeperPath) :
                getWebApi().getPublicResourceInfo(resourceKey);

        return resourceSingle
                .flatMap(new Function<Resource, SingleSource<List<ListItem>>>() {
                    @Override
                    public SingleSource<List<ListItem>> apply(Resource resource) throws Exception {
                        return Single.create(emitter -> emitter.onSuccess(
                                resource2itemList(resource)
                        ));
                    }
                });
    }


    public Single<List<Resource>> listRemoteDirNative(@NonNull String resourceKey,
                                                @Nullable String deeperPath) {
        checkNotNull(resourceKey);

        Single<Resource> resourceSingle = (null != deeperPath) ?
                getWebApi().getPublicResourceInfo(resourceKey, deeperPath) :
                getWebApi().getPublicResourceInfo(resourceKey);

        return resourceSingle
                .map(resource -> resource.getResourceList().getItems());
    }


    public Single<String> getDownloadLink(@NonNull String resourceKey,
                                          @Nullable String deeperPath) {
        checkNotNull(resourceKey);

        return getWebApi()
                .getPublicResourceDownloadLink(resourceKey, deeperPath)
                .map(Link::getHref);
    }


    private YandexWebApi getWebApi() {

        OkHttpClient.Builder okHttpClientBuilder = new OkHttpClient.Builder()
                .addInterceptor(getInterceptor());

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(okHttpClientBuilder.build())
                .build();

        return retrofit.create(YandexWebApi.class);
    }

    private Interceptor getInterceptor() {
        return chain -> {
            Request request = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")
                    .build();
            return chain.proceed(request);
        };
    }

    private List<ListItem> resource2itemList(Resource resource) {

        final List<ListItem> list = new ArrayList<>();

        for (Resource oneResource : resource.getResourceList().getItems()) {

            String name = oneResource.getName();

            ListItem item;

            if (oneResource.isDir())
                item = new DirItem(name);
            else {
                if ("image".equals(oneResource.getMediaType()))
                    item = new ImageItem(name, oneResource.getPreview());
                else
                    item = new FileItem(name);
            }

            String path = oneResource.getPath().getPath();

            item.setPath(path);

            list.add(item);
        }

        return list;
    }

}
