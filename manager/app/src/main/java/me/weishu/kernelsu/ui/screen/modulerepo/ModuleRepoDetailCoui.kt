package me.weishu.kernelsu.ui.screen.modulerepo

import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ChromeReaderMode
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.layout.Scaffold
import com.itos.coui.segmentbutton.SegmentedControl
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.RepoRelease
import me.weishu.kernelsu.ui.component.coui.*
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.markdown.GithubMarkdown
import me.weishu.kernelsu.ui.screen.scriptrun.lastRunText
import me.weishu.kernelsu.ui.util.isDownloadAvailable
import java.text.NumberFormat

@Composable
internal fun ModuleRepoDetailScreenCoui(state: ModuleRepoDetailUiState, actions: ModuleRepoDetailActions) {
    val scroll = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val tabs = listOf(stringResource(R.string.tab_readme), stringResource(R.string.tab_releases), stringResource(R.string.tab_info))
    val pager = rememberPagerState { tabs.size }
    val scope = rememberCoroutineScope()
    Scaffold(
        windowInsets = WindowInsets.safeDrawing,
        topBar = {
            CouiLargeTopBar(
                title = state.detail?.module?.moduleName ?: state.module.moduleName,
                scrollBehavior = scroll, onBack = actions.onBack, backContentDescription = stringResource(R.string.module_repos),
            ) {
                if (state.webUrl.isNotEmpty()) {
                    CouiIconButton(Icons.AutoMirrored.Outlined.ChromeReaderMode, stringResource(R.string.module_repo_homepage), actions.onOpenWebUrl)
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection)
            .padding(scroll.state.contentPadding(padding, LocalDensity.current)).consumeWindowInsets(padding)) {
            RepoDetailTabs(tabs, pager.currentPage) { scope.launch { pager.animateScrollToPage(it) } }
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                val detail = state.detail
                when {
                    page == 2 -> RepoDetailInfo(state, actions.onOpenUrl)
                    state.notInIndex -> RepoStateMessage(R.string.module_repo_not_in_index)
                    detail == null && state.loaded && state.loadFailed -> RepoStateMessage(R.string.module_repo_load_failed, actions.onRetry)
                    detail == null -> RepoStateMessage(R.string.processing)
                    else -> LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                        if (detail.fromCache) item { RepoNotice(R.string.module_repo_using_cache) }
                        if (page == 0) {
                            item {
                                when {
                                    detail.readmeHtml != null -> CouiPreferenceGroup { RepoHtml(detail.readmeHtml, detail.readmeBaseUrl) }
                                    detail.readmeFailed -> RepoStateMessage(R.string.module_repo_readme_failed, actions.onRetry)
                                    else -> RepoStateMessage(R.string.module_repo_no_readme)
                                }
                            }
                        } else {
                            items(detail.releases, key = { it.tag }, contentType = { "release" }) { release ->
                                CouiPreferenceGroup {
                                    val version = if (release.name == release.tag) release.version else release.tag + " · " + release.version
                                    RepoInfoRow(release.name, listOf(version, release.publishedAt).filter(String::isNotBlank).joinToString(" · "))
                                    release.changelogHtml?.let {
                                        Divider()
                                        RepoHtml(it, detail.readmeBaseUrl)
                                    }
                                    Divider()
                                    RepoArchive(release, state.canInstall, state.isScript, actions.onInstallModule, scope)
                                    Divider()
                                    RepoInfoRow(stringResource(R.string.module_repo_release_page), release.tagCommit.take(12), release.releaseUrl, actions.onOpenUrl)
                                    release.attestationUrl?.let { url ->
                                        Divider()
                                        RepoInfoRow(stringResource(R.string.module_repo_attestation), url = url, openUrl = actions.onOpenUrl)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RepoDetailTabs(tabs: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    if (Build.VERSION.SDK_INT >= 34) {
        SegmentedControl(modifier = modifier, labels = tabs, selectedIndex = selected, onSelected = onSelect)
    } else {
        val colors = CouiTheme.colorScheme
        Row(modifier.clip(CouiCapsuleShape).background(colors.card).padding(3.dp).selectableGroup()) {
            tabs.forEachIndexed { index, label ->
                val interactions = remember { MutableInteractionSource() }
                Box(
                    Modifier.weight(1f).heightIn(min = 44.dp).clip(CouiCapsuleShape)
                        .background(if (selected == index) colors.accent.copy(alpha = .14f) else Color.Transparent)
                        .couiButtonFeedback(interactionSource = interactions)
                        .selectable(selected == index, interactions, indication = null, role = Role.Tab) { onSelect(index) }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = label, kind = CouiTextKind.ItemValue, color = if (selected == index) colors.accentOnSurface else colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun RepoHtml(html: String, baseUrl: String) {
    var loading by remember(html, baseUrl) { mutableStateOf(true) }
    Box(Modifier.fillMaxWidth().padding(12.dp)) {
        GithubMarkdown(
            content = html, restrictedBaseUrl = baseUrl, containerColor = CouiTheme.colorScheme.card,
            onLoadingChange = { loading = it },
        )
        if (loading) RepoCaption(stringResource(R.string.processing))
    }
}

@Composable
private fun RepoArchive(release: RepoRelease, canInstall: Boolean, isScript: Boolean, install: (Uri) -> Unit, scope: CoroutineScope) {
    val context = LocalContext.current
    val handle = rememberReleaseDownload(release)
    val currentCanInstall = rememberUpdatedState(canInstall)
    val confirm = rememberConfirmDialog(onConfirm = {
        if (currentCanInstall.value && !handle.isDownloading) scope.startReleaseDownload(context, release, handle)
    })
    val confirmTitle = stringResource(if (isScript) R.string.script_run_title else R.string.module_install)
    val downloadMessage = stringResource(R.string.module_start_downloading, release.zipName)
    Item(summary = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            RepoCaption(formatFileSize(release.zipSize))
            SelectionContainer { RepoCaption("SHA-256: " + release.sha256) }
            if (release.immutable) RepoCaption(stringResource(R.string.module_repo_immutable_release))
            if (canInstall) {
                val uri = handle.downloadedUri
                val label = when {
                    uri != null -> stringResource(if (isScript) R.string.script_run else R.string.install)
                    handle.isDownloading -> NumberFormat.getPercentInstance().format(handle.progress / 100.0)
                    else -> stringResource(R.string.download)
                }
                Button(text = label, enabled = !handle.isDownloading, onClick = {
                    if (uri == null) {
                        confirm.showConfirm(title = confirmTitle, content = downloadMessage)
                    } else {
                        scope.launch {
                            if (isDownloadAvailable(uri)) {
                                if (currentCanInstall.value) install(uri)
                            } else {
                                handle.setDownloaded(null)
                            }
                        }
                    }
                })
            }
        }
    }) { Text(text = release.zipName, kind = CouiTextKind.ItemTitle) }
}

@Composable
private fun RepoDetailInfo(state: ModuleRepoDetailUiState, openUrl: (String) -> Unit) {
    val detail = state.detail
    val authors = detail?.module?.authorList?.map { AuthorArg(it.name, it.link) } ?: state.module.authorsList
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            if (state.notInIndex) RepoNotice(R.string.module_repo_not_in_index)
            if (state.isScript) {
                Text(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp),
                    text = lastRunText(LocalContext.current, state.lastRun), kind = CouiTextKind.GroupFooter)
            }
            if (detail?.healthStale == true) RepoNotice(R.string.module_repo_health_stale)
            if (detail?.fromCache == true) RepoNotice(R.string.module_repo_using_cache)
        }
        if (authors.isNotEmpty()) item {
            RepoNotice(R.string.module_author)
            CouiPreferenceGroup {
                authors.forEachIndexed { index, author ->
                    if (index > 0) Divider()
                    RepoInfoRow(author.name, url = author.link, openUrl = openUrl)
                }
            }
        }
        if (detail != null) item {
            RepoNotice(R.string.module_repos_source_code)
            CouiPreferenceGroup {
                RepoInfoRow(detail.sourceFullName, stringResource(R.string.module_repo_source_commit, detail.sourceCommit.take(12)), detail.sourceUrl, openUrl)
            }
            CouiPreferenceGroup {
                val module = detail.module
                RepoInfoRow(stringResource(R.string.module_version), module.latestVersion + " (" + module.latestVersionCode + ")")
                if (module.tags.isNotEmpty()) {
                    Divider()
                    RepoInfoRow(stringResource(R.string.module_repo_tags), module.tags.joinToString(", "))
                }
                module.stars?.let {
                    Divider()
                    val summary = listOfNotNull(NumberFormat.getIntegerInstance().format(it), module.starsRepository).joinToString(" · ")
                    RepoInfoRow(stringResource(R.string.module_repo_stars), summary, starsUrl(module.starsRepository), openUrl)
                }
                detail.license?.let {
                    Divider()
                    RepoInfoRow(stringResource(R.string.module_repo_license), it)
                }
                detail.homepage?.let {
                    Divider()
                    RepoInfoRow(stringResource(R.string.module_repo_homepage), it, it, openUrl)
                }
                detail.support?.let {
                    Divider()
                    RepoInfoRow(stringResource(R.string.module_repo_support), it, it, openUrl)
                }
                Divider()
                RepoInfoRow(stringResource(R.string.module_repo_integrity), stringResource(R.string.module_repo_integrity_desc))
            }
        }
    }
}

@Composable
private fun RepoInfoRow(title: String, summary: String? = null, url: String? = null, openUrl: ((String) -> Unit)? = null) {
    if (!url.isNullOrEmpty() && openUrl != null) {
        CouiPreferenceLink(title = title, summary = summary) { openUrl(url) }
    } else {
        Item(summary = summary?.let { { RepoCaption(it) } }) { Text(text = title, kind = CouiTextKind.ItemTitle) }
    }
}
