package com.dapascript.mever.feature.collection.screen.attr

import android.content.Context
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp80

internal object CollectionLandingScreenAttr {
    val FilterChipShape = RoundedCornerShape(Dp64)
    val PhoneShimmerPadding = PaddingValues(horizontal = Dp24, vertical = Dp16)
    val TabletCardVerticalPadding = PaddingValues(vertical = Dp16)
    val ListBottomContentPadding = PaddingValues(bottom = Dp80)

    enum class CollectionActionMenu(val resId: Int) {
        SELECT_ALL(R.string.select_all),
        SELECT_FILES(R.string.select_files),
        MORE(R.string.more),
        DELETE_ALL(R.string.delete_all),
        DELETE_SELECTED(R.string.delete_button),
        SHARE_SELECTED(R.string.share),
        PAUSE_ALL(R.string.pause_all),
        RESUME_ALL(R.string.resume_all),
        HIDE_FILTER(R.string.hide_filter),
        SHOW_FILTER(R.string.show_filter);

        fun getText(context: Context) = context.getString(resId)
    }
}