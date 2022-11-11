package com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.exceptions.NullResourceException;
import com.github.aakumykov.yandex_disk_monitor.exceptions.RequestErrorException;
import com.github.aakumykov.yandex_disk_monitor.fetch_result.ListFetchResult;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.MD5;
import com.github.aakumykov.yandex_disk_monitor.web_apis.YandexDiskWebApi;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Link;
import com.yandex.disk.rest.json.Resource;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import io.reactivex.Single;
import io.reactivex.SingleEmitter;
import io.reactivex.SingleOnSubscribe;
import io.reactivex.functions.Function;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class YandexDiskCloudAdapter implements CloudAdapter<Resource> {

    private static final String TAG = YandexDiskCloudAdapter.class.getSimpleName();
    private static final String DEFAULT_BASE_URL = "https://cloud-api.yandex.net/v1/disk/";
    private static final String SORT_BY_CREATED_DIRECT_KEY = "created";
    private static final String SORT_BY_CREATED_REVERSE_KEY = "-created";
    @NonNull private final String mBaseURL;


    public YandexDiskCloudAdapter() {
        mBaseURL = DEFAULT_BASE_URL;
    }

    public YandexDiskCloudAdapter(@NonNull String baseURL) {
        mBaseURL = baseURL;
    }


    @Override
    public <T> Single<List<CloudItem>> getList(T requestParams, int offset, int limit, boolean isDirectSortOrder) {

        YandexDiskRequestParams params = (YandexDiskRequestParams) requestParams;

        final String sortingKey = isDirectSortOrder ?
                SORT_BY_CREATED_DIRECT_KEY :
                SORT_BY_CREATED_REVERSE_KEY;

        Single<Resource> resourceSingle = webApi().getPublicResourceAsSingle(
                params.resourceKey,
                params.path,
                sortingKey,
                offset,
                limit);

        return resourceSingle2cloudItemListSingle(resourceSingle);
    }

    @Override
    public <T> Single<ListFetchResult<CloudItem>> getListFromOffsetToEnd(T requestParams,
                                                                    int offset,
                                                                    int limit,
                                                                    boolean isDirectSortOrder
    ) {
        final YandexDiskRequestParams params = (YandexDiskRequestParams) requestParams;

        return Single.create(new SingleOnSubscribe<ListFetchResult<CloudItem>>() {
            @Override
            public void subscribe(SingleEmitter<ListFetchResult<CloudItem>> emitter) throws Exception {

                final ListFetchResult<Resource> resourceListFetchResult = getListFromOffsetToEnd(
                        params.resourceKey, params.path, SORT_BY_CREATED_DIRECT_KEY, offset, limit);

                final ListFetchResult<CloudItem> cloudItemListFetchResult = new ListFetchResult<>();
                cloudItemListFetchResult.appendList(
                        resourceListFetchResult.getPayload().stream()
                                .map(resource -> object2cloudItem(resource))
                                .collect(Collectors.toList())
                );

                emitter.onSuccess(cloudItemListFetchResult);
            }
        });
    }

    @Override
    public <T> Single<String> getDownloadLink(T requestParams) {

        YandexDiskRequestParams params = (YandexDiskRequestParams) requestParams;

        return webApi()
                .getPublicResourceDownloadLink(params.resourceKey, params.path)
                .map(Link::getHref);
    }

    @Override
    public CloudItem object2cloudItem(@NonNull Resource resource) {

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



    private ListFetchResult<Resource> getListFromOffsetToEnd(@NonNull String resourceKey,
                                                            @Nullable String path,
                                                            @NonNull String orderKey,
                                                            int offset,
                                                            int limit
    ) {
        ListFetchResult<Resource> listFetchResult = new ListFetchResult<>();

        try {

            List<Resource> nextList = getResourceContents(resourceKey, path, orderKey, offset, limit);
            listFetchResult.appendList(nextList);

            while (nextList.size() > 0) {
                int newOffset = offset + listFetchResult.getListSize();
                nextList = getResourceContents(resourceKey, path, orderKey, newOffset, limit);
                listFetchResult.appendList(nextList);
            }
        }
        catch (Exception e) {
            listFetchResult.setError(e);
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
        }

        return listFetchResult;
    }

    private List<Resource> getResourceContents(@NonNull String resourceKey,
                                               @Nullable String path,
                                               @NonNull String orderKey,
                                               int offset,
                                               int limit
    ) throws IOException, RequestErrorException, NullResourceException
    {
        final Response<Resource> response = webApi()
                .getPublicResource(resourceKey, path, orderKey, offset, limit)
                .execute();

        if (!response.isSuccessful())
            throw new RequestErrorException(response.code(), response.message());

        Resource resource = response.body();
        if (null == resource)
            throw new NullResourceException();

        return resource.getResourceList().getItems();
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
                                .map(aResource -> object2cloudItem(aResource))
                                .collect(Collectors.toList());
                    }
                });
    }

}
