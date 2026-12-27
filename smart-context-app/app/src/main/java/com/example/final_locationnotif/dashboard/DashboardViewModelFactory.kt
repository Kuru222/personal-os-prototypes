package com.example.final_locationnotif.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.final_locationnotif.common.datastore.DatabaseProvider
import com.example.final_locationnotif.dashboard.repository.DashboardRepository
import com.example.final_locationnotif.location.engine.SmartLocationEngine

class DashboardViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    private val engine = SmartLocationEngine(appContext)

    private val locationDao =
        DatabaseProvider
            .locationDatabase(appContext)
            .locationDao()

    private val notificationDao =
        DatabaseProvider
            .notificationDatabase(appContext)
            .notificationDao()

    private val repository =
        DashboardRepository(
            locationDao,
            notificationDao
        )

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {

            return DashboardViewModel(
                engine,
                repository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}