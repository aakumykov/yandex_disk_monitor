package com.github.aakumykov.yandex_disk_monitor.main_activity_kt

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.github.aakumykov.yandex_disk_monitor.model.DiskItem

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