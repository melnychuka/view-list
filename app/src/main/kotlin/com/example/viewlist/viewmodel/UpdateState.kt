package com.example.viewlist.viewmodel

sealed class UpdateState {
    object Idle       : UpdateState()
    object Checking   : UpdateState()
    data class Available(val version: String, val apkUrl: String) : UpdateState()
    data class Downloading(val progress: Float) : UpdateState()
    object UpToDate   : UpdateState()
    data class Error(val message: String) : UpdateState()
}
