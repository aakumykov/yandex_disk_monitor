package com.github.aakumykov.yandex_disk_monitor.cloud_adapters;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.MD5;
import com.yandex.disk.rest.json.Resource;

import java.util.List;

import io.reactivex.Flowable;
import io.reactivex.Single;

public class YandexDiskCloudAdapter implements CloudAdapter<Resource> {

    @Nullable private static YandexDiskCloudAdapter sOurInstance;
    private final YandexDiskAdapter mYandexDiskAdapter;

    // FIXME: убрать это внутреннее состояние
    @Nullable private String mResourceKey;
    @Nullable private String mPathInsideResource;


    private YandexDiskCloudAdapter(YandexDiskAdapter yandexDiskAdapter) {
        mYandexDiskAdapter = yandexDiskAdapter;
    }

    public static synchronized YandexDiskCloudAdapter getInstance(YandexDiskAdapter yandexDiskAdapter) {
        if (null == sOurInstance)
            sOurInstance = new YandexDiskCloudAdapter(yandexDiskAdapter);
        return sOurInstance;
    }

    public YandexDiskCloudAdapter prepare(@NonNull String resourceKey, @Nullable String pathInsideResource) {
        mResourceKey = resourceKey;
        mPathInsideResource = pathInsideResource;
        return this;
    }


    @Override
    public Single<List<CloudItem>> getList() {

        if (null == mResourceKey)
            throw new IllegalStateException("Поле ResourceKey не может быть null");

        return mYandexDiskAdapter.listRemoteDir(mResourceKey, mPathInsideResource)
                .flatMap(resources -> Flowable.fromIterable(resources)
                        .map(this::resource2cloudItem)
                        .toList());
    }

    @Override
    public Single<List<CloudItem>> getUpdates(long fromTime) {
        throw new RuntimeException("Не реализовано");
    }

    @Override
    public CloudItem resource2cloudItem(@NonNull Resource resource) {
        return new CloudItem(
                resource.getName(),
                resource.isDir(),
                resource.getPublicKey(),
                resource.getPath().getPath(),
                resource.getPreview(),
                resource.getCreated().getTime(),
                resource.getModified().getTime(),
                fileNameForResource(resource)
        );
    }

    @NonNull @Override
    public String fileNameForResource(@NonNull Resource resource) {
        return MD5.hash(resource.getName() + resource.getModified());
    }
}
