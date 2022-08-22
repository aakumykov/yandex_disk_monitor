package com.github.aakumykov.yandex_disk_monitor.main_activity_kt

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding
import com.github.aakumykov.yandex_disk_monitor.model.DiskItem

class MainActivityKt : AppCompatActivity() {

    private lateinit var mViewBinding: ActivityMainBinding
    private lateinit var mViewModel: MainViewModelKt

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mViewBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mViewBinding.root)

        mViewModel = ViewModelProvider(this).get(MainViewModelKt::class.java)

        mViewModel.getList().observe(this, Observer<List<DiskItem>>{ list ->
            onListChanged(list)
        })

    }

    private fun onListChanged(list: List<DiskItem>) {

    }
}