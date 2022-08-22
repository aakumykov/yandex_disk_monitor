package com.github.aakumykov.yandex_disk_monitor

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MainViewModelKt : ViewModel() {

    private val listMutableLiveData: MutableLiveData<List<DiskItem>> by lazy {
        MutableLiveData<List<DiskItem>>().also {
            loadList()
        }
    }

    fun getList(): LiveData<List<DiskItem>> = listMutableLiveData

    private fun loadList() {

    }
}