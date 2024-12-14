package com.example.parkfinder.util

import com.example.parkfinder.util.Constants.Companion.NOTIFICATION_URL
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder

object HubConnectionManager {
    val hubConnection: HubConnection by lazy {
        HubConnectionBuilder.create(NOTIFICATION_URL)
            .withTransport(com.microsoft.signalr.TransportEnum.LONG_POLLING)
            .build()
    }
}