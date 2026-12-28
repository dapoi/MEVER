package com.dapascript.mever.feature.quicktool.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiImageGeneratorAttr.StyleOption
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiImageGeneratorAttr.getArtStyles
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
internal class QuickToolAiImageGeneratorViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : BaseViewModel() {
    val artStyles by lazy { getArtStyles(context) }
    var prompt by mutableStateOf("")
    var artStyleSelected by mutableStateOf<StyleOption?>(null)
}