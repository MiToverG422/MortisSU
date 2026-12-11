package me.weishu.kernelsu.ui.component.coui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Scaffold
import com.itos.coui.topappbar.CouiTopAppBarDefaults

@Composable
internal fun CouiPreferencePage(
    title: String,
    bottomInnerPadding: Dp = 0.dp,
    onBack: (() -> Unit)? = null,
    backContentDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    val behavior = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior { scroll.maxValue > 0 }
    Scaffold(
        modifier = Modifier.imePadding(),
        windowInsets = WindowInsets.safeDrawing,
        topBar = { CouiLargeTopBar(title, behavior, onBack, backContentDescription, actions) },
    ) { padding ->
        val contentPadding = behavior.state.contentPadding(padding, LocalDensity.current)
        Column(
            Modifier.fillMaxSize()
                .nestedScroll(behavior.nestedScrollConnection)
                .verticalScroll(scroll)
                .padding(contentPadding)
                .consumeWindowInsets(padding),
        ) {
            content()
            Spacer(Modifier.height(16.dp + (bottomInnerPadding - contentPadding.calculateBottomPadding()).coerceAtLeast(0.dp)))
        }
    }
}
