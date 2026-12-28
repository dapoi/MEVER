package com.dapascript.mever.feature.quicktool.screen.attr

import android.graphics.Bitmap
import android.graphics.Color.BLACK
import android.graphics.Color.BLUE
import android.graphics.Color.DKGRAY
import android.graphics.Color.MAGENTA
import android.graphics.Color.RED
import android.graphics.Color.WHITE
import android.net.Uri

internal object QuickToolAiBackgroundRemovalAttr {
    val QUICK_BACKGROUND_COLORS = listOf(WHITE, BLACK, RED, BLUE, MAGENTA, DKGRAY)

    internal data class SaveResult(
        val location: ImageLocation,
        val fileName: String
    ) {
        enum class ImageLocation {
            IN_APP, GALLERY
        }
    }

    sealed class BgRemovalType {
        internal object TransparentImage : BgRemovalType()
        internal data class CustomColor(val color: Int) : BgRemovalType()
        internal data class QuickColor(val color: Int) : BgRemovalType()
        internal data class CustomImage(val uri: Uri, val bitmap: Bitmap? = null) : BgRemovalType()
    }
}
