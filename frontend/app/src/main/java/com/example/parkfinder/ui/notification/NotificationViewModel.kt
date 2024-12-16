package com.example.parkfinder.ui.notification

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class NotificationViewModel : ViewModel() {
    private val _notificationState = mutableStateOf<NotificationState?>(null)
    val notificationState: State<NotificationState?> = _notificationState

    fun showNotification(message: String) {
        _notificationState.value = NotificationState(message)
    }

    fun dismissNotification() {
        _notificationState.value = null
    }
}

data class NotificationState(val message: String)
