package com.example.viewlist.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Path as NativePath
import androidx.core.graphics.PathParser
import com.example.viewlist.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CardFigures {
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    var clow: NativePath? = null
        private set
    var sakura: NativePath? = null
        private set

    fun preload(context: Context) {
        if (_ready.value) return
        clow   = loadPath(context, R.raw.clow_path)
        sakura = loadPath(context, R.raw.sakura_path)
        _ready.value = true
    }

    @SuppressLint("RestrictedApi")
    private fun loadPath(context: Context, rawRes: Int): NativePath? =
        try {
            val data = context.resources.openRawResource(rawRes).bufferedReader().readText()
            PathParser.createPathFromPathData(data)
        } catch (_: Exception) { null }
}
