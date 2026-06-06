package com.example.domain.model

data class AppSettings(
    val laptopIp: String = "192.168.1.100",
    val laptopPort: String = "8000",
    val isMockMode: Boolean = true,
    val isOnDeviceParsing: Boolean = true,
    val isTtsEnabled: Boolean = false
) {
    val baseUrl: String
        get() = "http://$laptopIp:$laptopPort"

    val wsUrl: String
        get() = "ws://$laptopIp:$laptopPort"
}
