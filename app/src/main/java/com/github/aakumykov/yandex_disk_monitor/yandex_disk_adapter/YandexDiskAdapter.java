package com.github.aakumykov.yandex_disk_monitor.yandex_disk_adapter;

/**
 * Задача адаптера: выдавать список файлов облачного каталога, по его id.
 */
public class YandexDiskAdapter {

    /*private static final String BASE_URL = "https://cloud-api.yandex.net/v1/disk/";

    private static final String ROOT_DIR_PATH = "/";


    public Single<List<Resource>> listRemoteDir(@NonNull String resourceKey,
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
                    item = new ImageItem(name);
                else
                    item = new FileItem(name);
            }

            String path = oneResource.getPath().getPath();

            item.setPath(path);

            list.add(item);
        }

        return list;
    }
*/
}
