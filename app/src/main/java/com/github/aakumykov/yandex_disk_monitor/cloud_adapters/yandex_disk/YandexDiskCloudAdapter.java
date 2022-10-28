package com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.MD5;
import com.github.aakumykov.yandex_disk_monitor.web_apis.YandexDiskWebApi;
import com.yandex.disk.rest.json.Link;
import com.yandex.disk.rest.json.Resource;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import io.reactivex.Single;
import io.reactivex.functions.Function;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class YandexDiskCloudAdapter implements CloudAdapter<Resource> {

    private static final String DEFAULT_BASE_URL = "https://cloud-api.yandex.net/v1/disk/";
    private static final String DEFAULT_SORTING_FIELD = "-created"; // "-" означает "в обратном порядке"
    @NonNull private final String mBaseURL;


    public YandexDiskCloudAdapter() {
        mBaseURL = DEFAULT_BASE_URL;
    }

    public YandexDiskCloudAdapter(@NonNull String baseURL) {
        mBaseURL = baseURL;
    }


    @Override
    public <T> Single<List<CloudItem>> getList(T requestParams) {

        YandexDiskRequestParams params = (YandexDiskRequestParams) requestParams;

        Single<Resource> resourceSingle = (null != params.path) ?
                webApi().getPublicResourceInfo(params.resourceKey, params.path, DEFAULT_SORTING_FIELD) :
                webApi().getPublicResourceInfo(params.resourceKey, DEFAULT_SORTING_FIELD);

        return resourceSingle2cloudItemListSingle(resourceSingle);
    }

    @Override
    public <T> Single<List<CloudItem>> getListFromOffset(T requestParams, int offset) {

        YandexDiskRequestParams params = (YandexDiskRequestParams) requestParams;

        Single<Resource> resourceSingle = (null != params.path) ?
                webApi().getPublicResourceInfoFromOffset(params.resourceKey, DEFAULT_SORTING_FIELD, offset) :
                webApi().getPublicResourceInfoFromOffset(params.resourceKey, params.path, DEFAULT_SORTING_FIELD, offset);

        return resourceSingle2cloudItemListSingle(resourceSingle);
    }

    @Override
    public <T> Single<String> getDownloadLink(T requestParams) {

        YandexDiskRequestParams params = (YandexDiskRequestParams) requestParams;

        return webApi()
                .getPublicResourceDownloadLink(params.resourceKey, params.path)
                .map(Link::getHref);
    }

    @Override
    public CloudItem resource2cloudItem(@NonNull Resource resource) {

        final long fetchTime = new Date().getTime();

        final String id = UUID.randomUUID().toString();

        return new CloudItem(
                resource.getName(),
                id,
                resource.isDir(),
                resource.getPublicKey(),
                resource.getPath().getPath(),
                resource.getPreview(),
                resource.getCreated().getTime(),
                resource.getModified().getTime(),
                fetchTime,
                fileNameForResource(resource)
        );
    }

    @NonNull @Override
    public String fileNameForResource(@NonNull Resource resource) {
        return MD5.hash(resource.getName() + resource.getModified());
    }



    private YandexDiskWebApi webApi() {

        OkHttpClient.Builder okHttpClientBuilder = new OkHttpClient.Builder()
                .addInterceptor(interceptor());

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(mBaseURL)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(okHttpClientBuilder.build())
                .build();

        return retrofit.create(YandexDiskWebApi.class);
    }

    private Interceptor interceptor() {
        return chain -> {
            Request request = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")
                    .build();
            return chain.proceed(request);
        };
    }


    private Single<List<CloudItem>> resourceSingle2cloudItemListSingle(Single<Resource> resourceSingle) {
        return resourceSingle
                .map(new Function<Resource, List<Resource>>() {
                    @Override
                    public List<Resource> apply(Resource resource) throws Exception {
                        return resource.getResourceList().getItems();
                    }
                })
                .map(new Function<List<Resource>, List<CloudItem>>() {
                    @Override
                    public List<CloudItem> apply(List<Resource> resourceList) throws Exception {
                        return resourceList.stream()
                                .map(aResource -> resource2cloudItem(aResource))
                                .collect(Collectors.toList());
                    }
                });
    }

}
