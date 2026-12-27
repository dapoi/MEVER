package com.dapascript.mever.core.common.ui.attr

import android.content.Context
import com.dapascript.mever.core.common.R

object MeverContentViewerAttr {
    enum class ContentViewerActionMenu(val resId: Int) {
        DELETE(R.string.delete_button),
        SHARE(R.string.share),
        EXTRACT_AUDIO(R.string.extract_audio);

        fun getText(context: Context) = context.getString(resId)
    }
}