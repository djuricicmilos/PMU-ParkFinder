package com.example.parkfinder.ui.notification

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class NotificationViewModel : ViewModel() {
    private val _notificationState = MutableLiveData<NotificationState?>()
    val notificationState: LiveData<NotificationState?> = _notificationState

    fun showNotification(message: String) {
        _notificationState.value = NotificationState(message)
    }

    fun dismissNotification() {
        _notificationState.value = null
    }
}

data class NotificationState(val message: String)
