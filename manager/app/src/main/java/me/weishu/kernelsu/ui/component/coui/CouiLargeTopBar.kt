package me.weishu.kernelsu.ui.component.coui

import android.os.Build
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiContentColor
import com.itos.coui.theme.LocalCouiTextStyle
import com.itos.coui.topappbar.CouiTopAppBarScrollBehavior
import com.itos.coui.topappbar.LargeTopAppBar
import com.itos.coui.topappbar.TopAppBarButton
import me.weishu.kernelsu.R

@Composable
internal fun CouiLargeTopBar(
    title: String,
    scrollBehavior: CouiTopAppBarScrollBehavior? = null,
    onBack: (() -> Unit)? = null,
    backContentDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    LargeTopAppBar(
        title = {
            BasicText(
                text = title,
                style = LocalCouiTextStyle.current.copy(
                    color = LocalCouiContentColor.current.takeOrElse { CouiTheme.colorScheme.onSurface },
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (onBack != null) {
                val description = backContentDescription ?: stringResource(R.string.navigate_back)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    TopAppBarButton(onClick = onBack) {
                        CouiIcon(Icons.AutoMirrored.Filled.ArrowBack, description)
                    }
                } else {
                    CouiIconButton(Icons.AutoMirrored.Filled.ArrowBack, description, onBack)
                }
            }
        },
        actions = actions,
        scrollBehavior = scrollBehavior,
    )
}
