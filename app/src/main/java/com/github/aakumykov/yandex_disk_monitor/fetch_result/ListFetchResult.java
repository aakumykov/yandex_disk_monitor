package com.github.aakumykov.yandex_disk_monitor.fetch_result;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class ListFetchResult<T> extends FetchResult<List<T>>{

    public ListFetchResult() {
        super(new ArrayList<>());
    }

    public void appendList(@NonNull List<T> appendedList) {
        List<T> existingList = getPayload();
        existingList.addAll(appendedList);
        setPayload(existingList);
    }

    public int getListSize() {
        return getPayload().size();
    }
}
