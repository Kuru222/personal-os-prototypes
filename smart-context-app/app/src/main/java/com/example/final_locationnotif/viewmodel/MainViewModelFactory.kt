package com.example.final_locationnotif.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.final_locationnotif.location.engine.SmartLocationEngine

class MainViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val engine =
        SmartLocationEngine(context.applicationContext)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {

            return MainViewModel(engine) as T

        }

        throw IllegalArgumentException(
            "Unknown ViewModel"
        )

    }

}