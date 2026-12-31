package com.quickdaily.ui
import android.content.Intent
import android.app.Activity
import android.content.ContentValues
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.provider.Settings
import android.provider.MediaStore
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import java.io.File
import java.io.FileOutputStream
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import com.quickdaily.R
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlin.math.roundToInt
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quickdaily.AppState
import com.quickdaily.BetaLogger
import com.quickdaily.BuildConfig
import com.quickdaily.DiaryConfig
import com.quickdaily.EditorToolbarAction
import com.quickdaily.EditorToolbarPolicy
import com.quickdaily.WikilinkIndexRepository
import com.quickdaily.WikilinkIndexState
import com.quickdaily.HomeEntryMode
import com.quickdaily.ObsidianConfigReadResult
import com.quickdaily.ObsidianConfigReadStatus
import com.quickdaily.QuickNoteWidget
import com.quickdaily.WidgetImageFileResolver
import com.quickdaily.QuickDailyReadWidget
import com.quickdaily.TaskWidget
import com.quickdaily.WidgetIconCatalog
import com.quickdaily.TaskCompletionSoundMode
import com.quickdaily.TaskCompletionSoundPolicy
import com.quickdaily.TaskCompletionTimestampPolicy
import com.quickdaily.FloatingNoteAppearance
import com.quickdaily.SponsorEntry
import com.quickdaily.SponsorEntryRegistry
import com.quickdaily.SponsorReadState
import com.quickdaily.SettingsSliderDefaults
import com.quickdaily.WidgetAppearance
import com.quickdaily.ShortcutPinResultReceiver
import com.quickdaily.WidgetImageCropActivity
import com.quickdaily.WidgetRefreshCoordinator
import com.quickdaily.LocaleController
import com.quickdaily.util.DateUtil
import com.quickdaily.util.ShortcutHelper
import com.quickdaily.util.UriUtil
import com.quickdaily.util.SafVirtualPath
import com.quickdaily.util.VaultStoragePrefs
import com.quickdaily.util.VaultValidationStatus
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.distinctUntilChanged
import com.quickdaily.ui.theme.LocalAppDimensions
import com.quickdaily.ui.theme.QuickDailyAccentPreset
import com.quickdaily.ui.theme.QuickDailyNightMode
import com.quickdaily.ui.theme.QuickDailyThemePreferences
import com.quickdaily.ui.theme.LocalQuickDailyMotion
import com.quickdaily.ui.theme.shouldShowDarkBackgroundBrightness


import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Checklist

import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

internal enum class SettingsTab(@androidx.annotation.StringRes val titleRes: Int) {
    QUICK_CAPTURE(R.string.qd_tab_quick_capture),
    WIDGETS(R.string.qd_tab_widgets),
    APPEARANCE(R.string.qd_tab_appearance),
    OTHER(R.string.qd_tab_other),
}

private const val DEFAULT_ANCHOR_TEXT = "## Journal"

private data class HiddenTextDraftRow(
    val id: Long,
    val text: String,
)

private val HiddenTextDraftListSaver = listSaver<List<HiddenTextDraftRow>, Any>(
    save = { rows ->
        buildList(rows.size * 2) {
            rows.forEach { row ->
                add(row.id)
                add(row.text)
            }
        }
    },
    restore = { flat ->
        buildList(flat.size / 2) {
            var index = 0
            while (index + 1 < flat.size) {
                val id = (flat[index] as? Number)?.toLong() ?: index.toLong()
                val text = flat[index + 1] as? String ?: ""
                add(HiddenTextDraftRow(id, text))
                index += 2
            }
        }
    },
)

private typealias ConfigChange = DiaryConfig.() -> DiaryConfig
private typealias OnConfigChange = (ConfigChange) -> Unit

internal data class SettingsConfigReadRequest(
    val generation: Long,
    val vaultPath: String,
    val customUri: String,
    val useCustomConfig: Boolean,
)

internal object SettingsConfigReadPolicy {
    fun canApply(
        request: SettingsConfigReadRequest,
        currentGeneration: Long,
        currentVaultPath: String,
        currentCustomUri: String,
        currentUseCustomConfig: Boolean,
    ): Boolean =
        request.generation == currentGeneration &&
            request.vaultPath == currentVaultPath.trim() &&
            request.customUri == currentCustomUri.trim().takeIf { currentUseCustomConfig }.orEmpty() &&
            request.useCustomConfig == currentUseCustomConfig
}

internal data class SettingsVaultPathDraft(
    val persistedVaultPath: String,
    val displayVaultPath: String,
    val manuallyEdited: Boolean = false,
) {
    val effectiveVaultPath: String
        get() = if (manuallyEdited) displayVaultPath.trim() else persistedVaultPath.trim()
}

internal object SettingsVaultPathPolicy {
    fun initial(persistedVaultPath: String, visiblePath: String): SettingsVaultPathDraft =
        SettingsVaultPathDraft(
            persistedVaultPath = persistedVaultPath.trim(),
            displayVaultPath = visiblePath.ifBlank { persistedVaultPath }.trim(),
            manuallyEdited = false,
        )

    fun onManualInput(current: SettingsVaultPathDraft, input: String): SettingsVaultPathDraft {
        val trimmed = input.trim()
        if (!current.manuallyEdited && trimmed == current.displayVaultPath.trim()) {
            return current.copy(displayVaultPath = input)
        }
        return current.copy(
            persistedVaultPath = trimmed,
            displayVaultPath = input,
            manuallyEdited = true,
        )
    }

    fun onPickedVault(pickedVaultPath: String, visiblePath: String): SettingsVaultPathDraft =
        SettingsVaultPathDraft(
            persistedVaultPath = pickedVaultPath.trim(),
            displayVaultPath = visiblePath.ifBlank { pickedVaultPath }.trim(),
            manuallyEdited = false,
        )

    fun resolveForSave(draft: SettingsVaultPathDraft, currentConfigVaultPath: String): String =
        if (draft.manuallyEdited) {
            draft.displayVaultPath.trim()
        } else {
            draft.persistedVaultPath.trim().ifBlank { currentConfigVaultPath.trim() }
        }

    fun showSafControls(fasCompatibilityMode: Boolean, vaultPath: String): Boolean =
        fasCompatibilityMode || SafVirtualPath.isSafPath(vaultPath)
}

private data class TimestampOption(val key: String, @androidx.annotation.StringRes val labelRes: Int)

private const val EXTERNAL_STORAGE_DOCUMENTS_AUTHORITY = "com.android.externalstorage.documents"

private fun vaultInitialDocumentUri(vaultPath: String): Uri? {
    SafVirtualPath.parse(vaultPath)?.rootUri?.let { return it }
    val normalized = vaultPath.replace('\\', '/').trimEnd('/')
    val externalRoot = "/storage/emulated/0/"
    if (!normalized.startsWith(externalRoot, ignoreCase = true)) return null
    val relativePath = normalized.substring(externalRoot.length).trimStart('/')
    if (relativePath.isBlank()) return null
    return DocumentsContract.buildDocumentUri(
        EXTERNAL_STORAGE_DOCUMENTS_AUTHORITY,
        "primary:$relativePath"
    )
}

private fun templatePathRelativeToVault(vaultPath: String, selectedPath: String): String {
    val vault = vaultPath.replace('\\', '/').trimEnd('/')
    val selected = selectedPath.replace('\\', '/').trim()
    if (vault.isNotBlank()) {
        if (selected.equals(vault, ignoreCase = true)) return ""
        val vaultPrefix = "$vault/"
        if (selected.startsWith(vaultPrefix, ignoreCase = true)) {
            return selected.substring(vaultPrefix.length)
        }
    }
    return selected
}

private fun defaultObsidianConfigFilePath(vaultPath: String): String {
    val normalizedVaultPath = vaultPath.replace('\\', '/').trimEnd('/')
    return if (normalizedVaultPath.isBlank()) {
        "/.obsidian/daily-notes.json"
    } else {
        "$normalizedVaultPath/.obsidian/daily-notes.json"
    }
}

private fun documentDisplayName(context: android.content.Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    } catch (_: Exception) {
        null
    }
}

private val timestampOptions = listOf(
    TimestampOption("none", R.string.qd_timestamp_none),
    TimestampOption("time_only", R.string.qd_timestamp_time_only),
    TimestampOption("time_only_seconds", R.string.qd_timestamp_time_only_seconds),
    TimestampOption("list", R.string.qd_timestamp_list),
    TimestampOption("ordered", R.string.qd_timestamp_ordered),
    TimestampOption("list_time", R.string.qd_timestamp_list_time),
    TimestampOption("list_time_seconds", R.string.qd_timestamp_list_time_seconds),
    TimestampOption("date_time", R.string.qd_timestamp_date_time),
    TimestampOption("list_date_time", R.string.qd_timestamp_list_date_time),
)

private data class NamingOption(val key: String, @androidx.annotation.StringRes val labelRes: Int)
private val namingOptions = listOf(
    NamingOption("original", R.string.qd_naming_original),
    NamingOption("timestamp_original", R.string.qd_naming_timestamp_original),
    NamingOption("custom", R.string.qd_naming_custom),
)

private val linkOptions = listOf(
    "described" to R.string.qd_link_markdown,
    "obsidian_wikilink" to R.string.qd_link_obsidian,
)

private val timestampOrderOptions = listOf(
    "above" to R.string.qd_settings_timestamp_above,
    "below" to R.string.qd_settings_timestamp_below,
)

private val widgetStyleOptions = listOf(
    "light" to R.string.qd_widget_style_light,
    "dark" to R.string.qd_widget_style_dark,
    "custom" to R.string.qd_widget_style_custom,
    "system" to R.string.qd_widget_style_system,
)

@Composable
private fun CollapsibleSettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = true,
    summary: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    val context = LocalContext.current
    val motionPolicy = LocalQuickDailyMotion.current
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            onClick = { expanded = !expanded },
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics {
                    stateDescription = if (expanded) {
                        context.getString(R.string.qd_settings_expanded)
                    } else {
                        context.getString(R.string.qd_settings_collapsed)
                    }
                },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.semantics { heading() },
                    )
                    if (!summary.isNullOrBlank()) {
                        Text(
                            summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = if (motionPolicy.reducedMotion) {
                EnterTransition.None
            } else {
                fadeIn(animationSpec = motionPolicy.effectSpec()) +
                    expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = motionPolicy.spatialSpec(),
                    )
            },
            exit = if (motionPolicy.reducedMotion) {
                ExitTransition.None
            } else {
                fadeOut(animationSpec = motionPolicy.effectSpec()) +
                    shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = motionPolicy.spatialSpec(),
                    )
            },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}

/** Conditional settings content uses the same motion contract as collapsible sections. */
@Composable
private fun AnimatedSettingsVisibility(
    visible: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val motionPolicy = LocalQuickDailyMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = if (motionPolicy.reducedMotion) {
            EnterTransition.None
        } else {
            fadeIn(animationSpec = motionPolicy.effectSpec()) +
                expandVertically(
                    expandFrom = Alignment.Top,
                    animationSpec = motionPolicy.spatialSpec(),
                )
        },
        exit = if (motionPolicy.reducedMotion) {
            ExitTransition.None
        } else {
            fadeOut(animationSpec = motionPolicy.effectSpec()) +
                shrinkVertically(
                    shrinkTowards = Alignment.Top,
                    animationSpec = motionPolicy.spatialSpec(),
                )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
private fun SettingsDropdownMenuItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            ),
        text = {
            Text(
                label,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        },
        onClick = onClick,
        trailingIcon = if (selected) {
            {
                Icon(
                    Icons.Default.Check,
                    contentDescription = stringResource(R.string.qd_settings_selected),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        } else null,
        // No leading slot: option text starts at the same inset as ordinary settings content.
        contentPadding = PaddingValues(horizontal = 16.dp),
    )
}

@Composable
private fun ResettableSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    onReset: () -> Unit,
    startLabel: String? = null,
    endLabel: String? = null,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    stateDescription: String? = null,
) {
    val context = LocalContext.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Slider(
                value = value,
                onValueChange = onValueChange,
                onValueChangeFinished = onValueChangeFinished,
                valueRange = valueRange,
                steps = steps,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (stateDescription.isNullOrBlank()) {
                            Modifier
                        } else {
                            Modifier.semantics { this.stateDescription = stateDescription }
                        },
                    ),
            )
            if (startLabel != null || endLabel != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        startLabel.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        endLabel.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Column(
            modifier = Modifier.width(56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconButton(
                onClick = onReset,
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = context.getString(R.string.qd_settings_reset_default) },
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
            }
            Text(
                stringResource(R.string.qd_common_reset),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CompactDropdownSetting(
    label: String,
    supportingText: String? = null,
    selectedKey: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val currentLabel = options.firstOrNull { it.first == selectedKey }?.second
        ?: options.firstOrNull()?.second.orEmpty()
    val resolvedSupportingText = supportingText?.takeIf { it.isNotBlank() }
    ListItem(
        modifier = modifier.fillMaxWidth(),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = { Text(label) },
        supportingContent = resolvedSupportingText?.let { text -> { Text(text) } },
        trailingContent = {
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(currentLabel)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    options.forEach { (key, optionLabel) ->
                        SettingsDropdownMenuItem(
                            label = optionLabel,
                            selected = key == selectedKey,
                            onClick = {
                                onSelect(key)
                                expanded = false
                            },
                        )
                    }
                }
            }
        },
    )
}

/** Settings dividers always use the same content inset, including the first row in a card. */
private val SettingsContentInset = 16.dp

@Composable
private fun SettingsDivider(
    modifier: Modifier = Modifier,
) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = SettingsContentInset),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )
}

@Composable
private fun SliderSettingLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(horizontal = SettingsContentInset),
    )
}

private fun settingSwitchDescription(
    enabled: Boolean,
    enabledText: String,
    disabledText: String,
): String {
    val description = if (enabled) enabledText else disabledText
    return if (description.endsWith("。")) description else "$description。"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    appState: AppState = viewModel(),
    onBack: () -> Unit,
    onExternalLaunch: () -> Unit = {},
    onRestartOnboarding: () -> Unit = {},
) {
    val context = LocalContext.current
    val navBarColorS = MaterialTheme.colorScheme.surface.toArgb()
    val windowSize = rememberQuickDailyWindowSize()
    val topBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    DisposableEffect(context, navBarColorS) {
        try {
            val window = (context as? Activity)?.window
            if (window != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                window.navigationBarColor = navBarColorS
            }
        } catch (_: Exception) { }
        onDispose { }
    }

    // Keep the State objects stable at the pager boundary. Individual tabs read the
    // values they need, so changing a switch does not recompose the whole settings
    // shell, tab row, and every neighboring page.
    val configState = appState.config.collectAsStateWithLifecycle()
    val obsidianSyncState = appState.obsidianSync.collectAsStateWithLifecycle()
    val todayPathState = appState.todayPath.collectAsStateWithLifecycle()
    val initialConfig = remember { appState.config.value }

    // ── Local edit state ──
    var vaultPathDraft by remember {
        mutableStateOf(
            SettingsVaultPathPolicy.initial(
                persistedVaultPath = initialConfig.vaultPath,
                visiblePath = VaultStoragePrefs.visibleLocalPath(initialConfig.vaultPath),
            ),
        )
    }
    val vaultPath = vaultPathDraft.effectiveVaultPath
    val vaultDisplayPath = vaultPathDraft.displayVaultPath
    var useSafVaultPicker by remember { mutableStateOf(false) }
    var obsidianVaultId by remember {
        mutableStateOf(
            context.getSharedPreferences("QuickDaily", android.content.Context.MODE_PRIVATE)
                .getString(VaultStoragePrefs.OBSIDIAN_VAULT_ID_KEY, "")
                .orEmpty(),
        )
    }
    var obsidianConfigUri by remember { mutableStateOf(initialConfig.obsidianConfigUri) }
    var useCustomObsidianConfigPath by remember { mutableStateOf(initialConfig.useCustomObsidianConfigPath) }
    var obsidianConfigFolder by remember { mutableStateOf(initialConfig.obsidianConfigFolder) }
    var diaryFolder by remember { mutableStateOf(initialConfig.diaryFolder) }
    var dateFormat by remember { mutableStateOf(initialConfig.dateFormat) }
    var templatePath by remember { mutableStateOf(initialConfig.templatePath) }
    var anchorText by remember { mutableStateOf(initialConfig.anchorText) }
    var imageStoragePath by remember { mutableStateOf(initialConfig.imageStoragePath) }

    LaunchedEffect(
        configState.value.diaryFolder,
        configState.value.dateFormat,
        configState.value.templatePath,
        configState.value.imageStoragePath,
        configState.value.obsidianConfigFolder,
    ) {
        if (vaultPath == configState.value.vaultPath) {
            diaryFolder = configState.value.diaryFolder
            dateFormat = configState.value.dateFormat
            templatePath = configState.value.templatePath
            imageStoragePath = configState.value.imageStoragePath
            obsidianConfigFolder = configState.value.obsidianConfigFolder
        }
    }

   var obsidianDetected by remember { mutableStateOf(false) }
   var obsidianMsg by remember { mutableStateOf("") }
   val scope = rememberCoroutineScope()
   var configReadGeneration by remember { mutableLongStateOf(0L) }
   var configReadJob by remember { mutableStateOf<Job?>(null) }
    var widgetImageUri by rememberSaveable { mutableStateOf(initialConfig.widgetImageUri) }
    var pendingImageUri by remember { mutableStateOf<Uri?>(null) }

    fun isCurrentConfigRead(request: SettingsConfigReadRequest): Boolean =
        SettingsConfigReadPolicy.canApply(
            request = request,
            currentGeneration = configReadGeneration,
            currentVaultPath = vaultPath,
            currentCustomUri = obsidianConfigUri,
            currentUseCustomConfig = useCustomObsidianConfigPath,
        )

    fun launchObsidianConfigRead(
        requestedVaultPath: String = vaultPath,
        requestedCustomUri: String = obsidianConfigUri,
        requestedUseCustomConfig: Boolean = useCustomObsidianConfigPath,
        requestedConfigFolder: String = obsidianConfigFolder,
    ) {
        val request = SettingsConfigReadRequest(
            generation = configReadGeneration + 1L,
            vaultPath = requestedVaultPath.trim(),
            customUri = requestedCustomUri.trim().takeIf { requestedUseCustomConfig }.orEmpty(),
            useCustomConfig = requestedUseCustomConfig,
        )
        configReadGeneration = request.generation
        configReadJob?.cancel()
        configReadJob = scope.launch {
            appState.updateConfig { current -> current.copy(
                vaultPath = request.vaultPath, obsidianConfigUri = request.customUri,
                useCustomObsidianConfigPath = request.useCustomConfig,
                obsidianConfigFolder = requestedConfigFolder.trim(),
                fasCompatibilityMode = if (SafVirtualPath.isSafPath(request.vaultPath)) true else current.fasCompatibilityMode,
            ) }
            val result = appState.syncObsidianConfig()
            if (!isCurrentConfigRead(request)) return@launch
            val effective = appState.config.value
            diaryFolder = effective.diaryFolder
            dateFormat = effective.dateFormat
            templatePath = effective.templatePath
            imageStoragePath = effective.imageStoragePath
            obsidianDetected = result.dailyStatus == "ok" || result.appStatus == "ok" ||
                result.dailyStatus == "invalid_fields" || result.appStatus == "invalid_fields"
            obsidianMsg = context.getString(if (obsidianDetected) R.string.qd_ob_sync_done else R.string.qd_ob_sync_retained)
        }
    }

    // ── Update check state ──
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<com.quickdaily.util.ReleaseInfo?>(null) }
    var updateStatus by remember { mutableStateOf("") }
    var updateErrors by remember { mutableStateOf<List<com.quickdaily.util.SourceError>>(emptyList()) }
    var isLatest by remember { mutableStateOf(false) }

    // ── Tab state ──
    val tabs = remember { SettingsTab.entries }
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    var prefetchAdjacentPages by remember { mutableStateOf(false) }
    val settledPage by remember {
        derivedStateOf { pagerState.settledPage }
    }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        yield()
        prefetchAdjacentPages = true
        BetaLogger.log("Settings/Pager", "adjacent_prefetch_enabled=true")
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                val settledAt = SystemClock.elapsedRealtime()
                BetaLogger.log(
                    "Settings/Pager",
                    "settled_page=$page title=${tabs.getOrNull(page)?.let { context.getString(it.titleRes) }.orEmpty()} deferred_work=start",
                )
                withFrameNanos { }
                yield()
                BetaLogger.log(
                    "Settings/Pager",
                    "settled_page=$page deferred_work=frame_priority_done durationMs=${SystemClock.elapsedRealtime() - settledAt}",
                )
            }
    }

    // ── Picker launchers ──
    val vaultPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
            val path = withContext(Dispatchers.IO) { VaultStoragePrefs.selectVault(context, it, useSafVaultPicker) }
            if (path != null) {
                vaultPathDraft = SettingsVaultPathPolicy.onPickedVault(
                    pickedVaultPath = path,
                    visiblePath = VaultStoragePrefs.visibleLocalPath(path),
                )
                obsidianConfigUri = ""
                useCustomObsidianConfigPath = false
                launchObsidianConfigRead(
                    requestedVaultPath = path,
                    requestedCustomUri = "",
                    requestedUseCustomConfig = false,
                )
                WikilinkIndexRepository.refresh(context, path)
            } else {
                obsidianMsg = context.getString(R.string.qd_vault_local_unavailable)
            }
            }
        }
    }

    val imageStoragePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) { }
            val relative = VaultStoragePrefs.relativePathForTreeUri(vaultPath, it)
            if (relative != null) {
                imageStoragePath = relative
            } else if (SafVirtualPath.parse(vaultPath) == null) {
                val path = UriUtil.treeUriToPath(it)
                if (path != null) imageStoragePath = if (vaultPath.isNotBlank() && path.startsWith(vaultPath)) {
                    path.removePrefix(vaultPath).trimStart('/')
                } else {
                    path
                }
            } else {
                obsidianMsg = context.getString(R.string.qd_settings_attachment_folder_invalid)
            }
        }
    }



    val diaryFolderPicker = rememberLauncherForActivityResult(

        ActivityResultContracts.OpenDocumentTree()

    ) { uri: Uri? ->

        uri?.let {
            val relative = VaultStoragePrefs.relativePathForTreeUri(vaultPath, it)
            if (relative != null) {
                diaryFolder = relative
            } else if (SafVirtualPath.parse(vaultPath) == null) {
                val path = com.quickdaily.util.UriUtil.treeUriToPath(it)
                if (path != null) diaryFolder = if (vaultPath.isNotBlank() && path.startsWith(vaultPath)) {
                    path.removePrefix(vaultPath).trimStart('/')
                } else {
                    path
                }
            } else {
                obsidianMsg = context.getString(R.string.qd_settings_diary_folder_invalid)
            }
        }

    }

    val templatePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val resultIntent = result.data ?: return@rememberLauncherForActivityResult
        val uri = resultIntent.data
            ?: resultIntent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            ?: return@rememberLauncherForActivityResult
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) { }

        val virtualPath = VaultStoragePrefs.virtualPathForDocumentUri(context, vaultPath, uri)
        val path = if (virtualPath == null) UriUtil.documentUriToPath(uri) else virtualPath
        templatePath = if (virtualPath != null) {
            SafVirtualPath.parse(virtualPath)?.relativePath.orEmpty().ifBlank { virtualPath }
        } else if (path != null) {
            templatePathRelativeToVault(vaultPath, path)
        } else {
            documentDisplayName(context, uri) ?: uri.toString()
        }
    }

    var configFolderPickerVault by remember { mutableStateOf("") }
    val obsidianFolderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        val requestedVault = configFolderPickerVault
        scope.launch {
            val selectedFolder = withContext(Dispatchers.IO) {
                runCatching {
                    val relative = VaultStoragePrefs.relativePathForTreeUri(requestedVault, uri)
                    if (relative != null) com.quickdaily.ObsidianConfigFolderPolicy.fromRelativePath(relative)
                    else if (!SafVirtualPath.isSafPath(requestedVault)) {
                        UriUtil.treeUriToPath(uri)?.let { com.quickdaily.ObsidianConfigFolderPolicy.fromLocalSelection(requestedVault, it) }
                    } else null
                }.getOrNull()
            }
            if (vaultPath.trim() != requestedVault) return@launch
            if (selectedFolder == null) {
                android.widget.Toast.makeText(context, context.getString(R.string.qd_ob_config_folder_invalid), android.widget.Toast.LENGTH_LONG).show()
                return@launch
            }
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            obsidianConfigFolder = selectedFolder
            useCustomObsidianConfigPath = true
            appState.updateConfig { current -> current.copy(vaultPath = requestedVault, obsidianConfigFolder = selectedFolder,
                useCustomObsidianConfigPath = true) }
            launchObsidianConfigRead(
                requestedVaultPath = requestedVault,
                requestedUseCustomConfig = true,
                requestedConfigFolder = selectedFolder,
            )
        }
    }

    val obsidianConfigPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) { }
        obsidianConfigUri = uri.toString()
        useCustomObsidianConfigPath = true
        appState.updateConfig { current ->
            current.copy(
                vaultPath = vaultPath.trim(),
                obsidianConfigUri = uri.toString(),
                useCustomObsidianConfigPath = true,
            )
        }
        launchObsidianConfigRead(
            requestedVaultPath = vaultPath,
            requestedCustomUri = uri.toString(),
            requestedUseCustomConfig = true,
        )
    }

   val internalCropLauncher = rememberLauncherForActivityResult(
       ActivityResultContracts.StartActivityForResult()
   ) { result ->
       com.quickdaily.BetaLogger.log("WidgetCrop", "resultCode=${result.resultCode} resultPath=${result.data?.getStringExtra(WidgetImageCropActivity.EXTRA_RESULT_PATH)}")
       if (result.resultCode == Activity.RESULT_OK) {
           val savedPath = result.data?.getStringExtra(WidgetImageCropActivity.EXTRA_RESULT_PATH)
           if (savedPath != null && File(savedPath).isFile) {
           widgetImageUri = "file://$savedPath"
           appState.updateConfig { current -> current.copy(widgetImageUri = widgetImageUri) }
           QuickNoteWidget.updateAllWidgets(context)
           ShortcutHelper.updateAllShortcuts(context)
           }
       }
   }

   val imagePicker = rememberLauncherForActivityResult(
       ActivityResultContracts.OpenDocument()
   ) { uri: Uri? ->
       uri?.let { srcUri ->
           val readable = runCatching {
               context.contentResolver.openInputStream(srcUri)?.use { stream ->
                   stream.read(ByteArray(1))
               } != null
           }.getOrElse { error ->
               com.quickdaily.BetaLogger.log(
                   "WidgetCrop",
                   "source uri unreadable uri=$srcUri exception=${error.javaClass.simpleName}",
               )
               false
           }
           if (!readable) {
               android.widget.Toast.makeText(
                   context,
                   context.getString(R.string.qd_settings_image_read_failed),
                   android.widget.Toast.LENGTH_LONG,
               ).show()
               return@rememberLauncherForActivityResult
           }
           // OpenDocument grants a persistable read permission. Keep it before handing
           // the URI to the crop Activity because some document providers revoke the
           // transient picker grant as soon as the picker closes.
           try {
               context.contentResolver.takePersistableUriPermission(
                   srcUri,
                   Intent.FLAG_GRANT_READ_URI_PERMISSION,
               )
           } catch (error: Throwable) {
               BetaLogger.log(
                   "WidgetCrop",
                   "persist read permission failed uri=$srcUri exception=${error.javaClass.simpleName}",
               )
           }
           // The document picker has resumed MainActivity and cleared its external-launch
           // guard. Set it again before opening our crop Activity so onUserLeaveHint()
           // does not finish the entire task and send the user back to the launcher.
           onExternalLaunch()
           BetaLogger.log("WidgetCrop", "launch crop uri=$srcUri")
           try {
               internalCropLauncher.launch(
                   Intent(context, WidgetImageCropActivity::class.java).apply {
                       setDataAndType(
                           srcUri,
                           context.contentResolver.getType(srcUri) ?: "image/*",
                       )
                       addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                   }
               )
           } catch (error: Throwable) {
               BetaLogger.log(
                   "WidgetCrop",
                   "launch crop failed uri=$srcUri exception=${error.javaClass.simpleName}",
               )
               android.widget.Toast.makeText(
                   context,
                   context.getString(R.string.qd_settings_image_read_failed),
                   android.widget.Toast.LENGTH_LONG,
               ).show()
           }
       }
   }
   
    fun buildConfig(currentConfig: DiaryConfig): DiaryConfig = currentConfig.copy(
        vaultPath = SettingsVaultPathPolicy.resolveForSave(vaultPathDraft, currentConfig.vaultPath),
        obsidianConfigUri = obsidianConfigUri.trim(),
        useCustomObsidianConfigPath = useCustomObsidianConfigPath,
        obsidianConfigFolder = obsidianConfigFolder.trim(),
        diaryFolder = diaryFolder.trim(),
        dateFormat = dateFormat.trim().ifBlank { "YYYY-MM-DD" },
        templatePath = templatePath.trim(),
        anchorText = anchorText,
        widgetImageUri = widgetImageUri,
        imageStoragePath = imageStoragePath.trim(),
    )

    fun saveFull() {
        appState.updateConfig(::buildConfig)
    }

    fun saveHiddenTexts(values: List<String>) {
        val result = appState.updateConfig { current ->
            current.copy(hiddenDisplayTexts = values)
        }
        if (result.hiddenDisplayTextsChanged) {
            WidgetRefreshCoordinator.refreshRead(context, immediate = true)
            WidgetRefreshCoordinator.refreshTasks(context, immediate = true)
        }
    }

    fun savePathsAndRefreshIndex() {
        val previousVault = appState.config.value.vaultPath
        saveFull()
        val nextVault = vaultPath.trim()
        if (nextVault.isNotBlank() && nextVault != previousVault) {
            WikilinkIndexRepository.refresh(context, nextVault)
        }
    }

    fun saveAndBack() {
        saveFull()
        onBack()
    }

    BackHandler(onBack = ::saveAndBack)

    Scaffold(
        modifier = Modifier.nestedScroll(topBarScrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.qd_editor_settings)) },
                navigationIcon = {
                    IconButton(onClick = ::saveAndBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.qd_onboarding_previous))
                    }
                },
                actions = {
                    IconButton(onClick = ::saveAndBack) {
                        Icon(Icons.Default.Check, stringResource(R.string.qd_common_save))
                    }
                },
                scrollBehavior = topBarScrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .then(if (windowSize.isLarge) Modifier.widthIn(max = 1200.dp) else Modifier),
        ) {
            PrimaryScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurface,
                edgePadding = 0.dp,
            ) {
                tabs.forEachIndexed { index, tab ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(stringResource(tab.titleRes)) }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = if (prefetchAdjacentPages) 1 else 0,
            ) { page ->
                when (tabs[page]) {
                    SettingsTab.QUICK_CAPTURE -> StructuredEditorSettingsTab(
                        vaultPath = vaultPath,
                        configState = configState,
                        anchorText = anchorText,
                        onAnchorTextChange = { anchorText = it },
                        onConfigChange = { change -> appState.updateConfig(change) },
                        onHiddenTextsSave = ::saveHiddenTexts,
                        onRefreshWikilinkIndex = { WikilinkIndexRepository.refresh(context, vaultPath) },
                        onSave = ::saveAndBack,
                        isActive = settledPage == page,
                    )
                    SettingsTab.WIDGETS -> key(widgetImageUri) {
                        StructuredWidgetsTab(
                            configState = configState,
                            onConfigChange = { change ->
                                appState.updateConfig(change)
                                QuickNoteWidget.updateAllWidgets(context)
                                WidgetRefreshCoordinator.refreshAll(context)
                            },
                            context = context,
                            onSave = { saveFull(); onBack() },
                        )
                    }
                    SettingsTab.APPEARANCE -> key(widgetImageUri) {
                        StructuredAppearanceTab(
                            context = context,
                            configState = configState,
                            widgetImageUri = widgetImageUri,
                            onConfigChange = { change ->
                                appState.updateConfig(change)
                                QuickNoteWidget.updateAllWidgets(context)
                                WidgetRefreshCoordinator.refreshAll(context)
                                FloatingNoteAppearance.refresh(context)
                            },
                            onPickImage = {
                                onExternalLaunch()
                                imagePicker.launch(arrayOf("image/*"))
                            },
                            onResetImage = {
                                widgetImageUri = ""
                                appState.updateConfig { current -> current.copy(widgetImageUri = "") }
                                WidgetImageFileResolver.clearInternalCrops(context)
                                QuickNoteWidget.updateAllWidgets(context)
                                ShortcutHelper.updateAllShortcuts(context)
                            },
                            onSave = { saveFull(); onBack() },
                            isActive = settledPage == page,
                        )
                    }
                    SettingsTab.OTHER -> OtherTab(
                        syncState = obsidianSyncState,
                        vaultPath = vaultPath,
                        vaultDisplayPath = vaultDisplayPath,
                        obsidianVaultId = obsidianVaultId,
                        obsidianConfigUri = obsidianConfigUri,
                        useCustomObsidianConfigPath = useCustomObsidianConfigPath,
                        obsidianConfigFolder = obsidianConfigFolder,
                        diaryFolder = diaryFolder,
                        dateFormat = dateFormat,
                        templatePath = templatePath,
                        imageStoragePath = imageStoragePath,
                        todayPathState = todayPathState,
                        obsidianDetected = obsidianDetected,
                        obsidianMsg = obsidianMsg,
                        onVaultPathChange = { vaultPathDraft = SettingsVaultPathPolicy.onManualInput(vaultPathDraft, it) },
                        onObsidianConfigFolderChange = { obsidianConfigFolder = it },
                        onObsidianVaultIdChange = {
                            obsidianVaultId = it
                            context.getSharedPreferences("QuickDaily", android.content.Context.MODE_PRIVATE)
                                .edit()
                                .putString(VaultStoragePrefs.OBSIDIAN_VAULT_ID_KEY, it.trim())
                                .apply()
                        },
                        onDiaryFolderChange = { diaryFolder = it },
                        onDateFormatChange = { dateFormat = it },
                        onTemplatePathChange = { templatePath = it },
                        onImageStoragePathChange = { imageStoragePath = it },
                        onCustomObsidianConfigPathChange = { enabled ->
                            useCustomObsidianConfigPath = enabled
                            if (!enabled) obsidianConfigUri = ""
                        },
                        onPickVault = { useSafVaultPicker = false; onExternalLaunch(); vaultPicker.launch(null) },
                        onPickSafVault = { useSafVaultPicker = true; onExternalLaunch(); vaultPicker.launch(null) },
                        onPickObsidianFolder = {
                            configFolderPickerVault = vaultPath.trim()
                            onExternalLaunch()
                            val initial = SafVirtualPath.parse(configFolderPickerVault)?.rootUri
                                ?: vaultInitialDocumentUri("${configFolderPickerVault.trimEnd('/')}/${obsidianConfigFolder.ifBlank { appState.config.value.obsidianConfigFolder }}")
                            obsidianFolderPicker.launch(initial)
                        },
                        onPickObsidianConfig = {
                            onExternalLaunch()
                            obsidianConfigPicker.launch(arrayOf("application/json", "text/plain"))
                        },
                        onClearObsidianConfig = {
                            obsidianConfigUri = ""
                            useCustomObsidianConfigPath = false
                        },
                        onPickTemplate = {
                            onExternalLaunch()
                            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
                                .addCategory(Intent.CATEGORY_OPENABLE)
                                .setType("*/*")
                            vaultInitialDocumentUri(vaultPath)?.let {
                                intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, it)
                            }
                            templatePicker.launch(intent)
                        },
                        onPickImageStorage = {
                            onExternalLaunch()
                            imageStoragePicker.launch(vaultInitialDocumentUri(vaultPath))
                        },
                        onPickDiaryFolder = {
                            onExternalLaunch()
                            diaryFolderPicker.launch(vaultInitialDocumentUri(vaultPath))
                        },
                        onReadObsidianConfig = { launchObsidianConfigRead() },
                        onSavePaths = ::savePathsAndRefreshIndex,
                        vaultEnabled = vaultPath.isNotBlank(),
                        onRestartOnboarding = onRestartOnboarding,
                        configState = configState,
                        isCheckingUpdate = isCheckingUpdate,
                        updateInfo = updateInfo,
                        updateStatus = updateStatus,
                        updateErrors = updateErrors,
                        isLatest = isLatest,
                        context = context,
                        onConfigChange = { change -> appState.updateConfig(change) },
                        onCheckUpdate = {
                            isCheckingUpdate = true
                            updateInfo = null
                            updateErrors = emptyList()
                            isLatest = false
                            updateStatus = context.getString(R.string.qd_settings_checking_update)
                            scope.launch {
                                val result = com.quickdaily.util.UpdateChecker.checkUpdate(
                                    currentVersion = BuildConfig.VERSION_NAME, context = context
                                ) { progress -> updateStatus = progress.resolve(context).toString() }
                                when (result) {
                                    is com.quickdaily.util.UpdateResult.UpdateAvailable -> {
                                        updateInfo = result.info; updateStatus = ""
                                    }
                                    com.quickdaily.util.UpdateResult.UpToDate -> {
                                        isLatest = true; updateStatus = ""
                                    }
                                    is com.quickdaily.util.UpdateResult.Failed -> {
                                        updateErrors = result.errors; updateStatus = ""
                                    }
                                    else -> { updateStatus = "" }
                                }
                                isCheckingUpdate = false
                            }
                        }
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════
// Tab 1: Diary Storage
// ══════════════════════════════════════════════════════════

@Composable
private fun DiaryStorageTab(
    vaultPath: String,
    vaultDisplayPath: String,
    syncState: State<com.quickdaily.ObsidianSyncState>,
    obsidianVaultId: String,
    obsidianConfigUri: String,
    useCustomObsidianConfigPath: Boolean,
    obsidianConfigFolder: String,
    diaryFolder: String,
    dateFormat: String,
    templatePath: String,
    imageStoragePath: String,
    todayPathState: State<String>,
    obsidianDetected: Boolean,
    obsidianMsg: String,
    onVaultPathChange: (String) -> Unit,
    onObsidianConfigFolderChange: (String) -> Unit,
    onObsidianVaultIdChange: (String) -> Unit,
    onDiaryFolderChange: (String) -> Unit,
    onDateFormatChange: (String) -> Unit,
    onTemplatePathChange: (String) -> Unit,
    onImageStoragePathChange: (String) -> Unit,
    configState: State<DiaryConfig>,
    onConfigChange: OnConfigChange,
    onCustomObsidianConfigPathChange: (Boolean) -> Unit,
    onReadObsidianConfig: () -> Unit,
    onPickObsidianConfig: () -> Unit,
    onPickObsidianFolder: () -> Unit,
    onClearObsidianConfig: () -> Unit,
    onPickVault: () -> Unit,
    onPickTemplate: () -> Unit,
    onPickImageStorage: () -> Unit,

    onPickDiaryFolder: () -> Unit,
    onSave: () -> Unit,
    vaultEnabled: Boolean,
    embedded: Boolean = false,
    onPickSafVault: () -> Unit = onPickVault,
) {
    val todayPath by todayPathState
    val config by configState
    val context = LocalContext.current
    val sync by syncState
    val sameVault = vaultPath.trim() == config.vaultPath
    val dailySynced = sameVault && sync.dailyLoaded
    val appSynced = sameVault && sync.appLoaded
    Column(
        modifier = (if (embedded) Modifier.fillMaxWidth() else Modifier.fillMaxSize().verticalScroll(rememberScrollState()))
            .padding(if (embedded) 0.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.qd_settings_vault_config), style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = vaultDisplayPath,
                    onValueChange = onVaultPathChange,
                    label = { Text(stringResource(R.string.qd_settings_vault_path)) },
                    placeholder = { Text("/storage/emulated/0/Documents/Vault") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Storage, null, Modifier.size(20.dp)) },
                    trailingIcon = {
                        IconButton(onClick = onPickVault) {
                            Icon(Icons.Default.FolderOpen, stringResource(R.string.qd_settings_choose_folder))
                        }
                    }
                )

                Text(stringResource(R.string.qd_vault_local_hint), style = MaterialTheme.typography.bodySmall)
                ListItem(
                    headlineContent = { Text(stringResource(R.string.qd_settings_fas_mode)) },
                    trailingContent = {
                        Checkbox(checked = config.fasCompatibilityMode,
                            onCheckedChange = { enabled -> onConfigChange { copy(fasCompatibilityMode = enabled) } })
                    },
                    modifier = Modifier.fillMaxWidth().clickable {
                        onConfigChange { copy(fasCompatibilityMode = !fasCompatibilityMode) }
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
                AnimatedSettingsVisibility(
                    visible = SettingsVaultPathPolicy.showSafControls(
                        fasCompatibilityMode = config.fasCompatibilityMode,
                        vaultPath = vaultPath.ifBlank { config.vaultPath },
                    ),
                ) {
                TextButton(onClick = onPickSafVault) { Text(stringResource(R.string.qd_vault_saf_mode)) }
                OutlinedTextField(
                    value = obsidianVaultId,
                    onValueChange = onObsidianVaultIdChange,
                    label = { Text(stringResource(R.string.qd_settings_vault_id)) },
                    supportingText = {
                        Text(
                            if (SafVirtualPath.parse(vaultPath) != null) {
                                stringResource(R.string.qd_settings_vault_id_saf_help)
                            } else {
                                stringResource(R.string.qd_settings_vault_id_path_help)
                            },
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                }

                SettingsDivider()

                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCustomObsidianConfigPathChange(!useCustomObsidianConfigPath) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = { Text(stringResource(R.string.qd_settings_custom_config_title)) },
                    supportingContent = {
                        Text(
                            settingSwitchDescription(
                                enabled = useCustomObsidianConfigPath,
                                enabledText = stringResource(R.string.qd_settings_custom_config_enabled),
                                disabledText = stringResource(R.string.qd_settings_custom_config_disabled),
                            ),
                        )
                    },
                    trailingContent = {
                        Checkbox(
                            checked = useCustomObsidianConfigPath,
                            onCheckedChange = onCustomObsidianConfigPathChange
                        )
                    }
                )

                AnimatedSettingsVisibility(visible = useCustomObsidianConfigPath) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = onPickObsidianConfig, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.FileOpen, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(if (obsidianConfigUri.isBlank()) R.string.qd_settings_select_config else R.string.qd_settings_reselect))
                        }
                        if (obsidianConfigUri.isNotBlank()) {
                            IconButton(onClick = onClearObsidianConfig) {
                                Icon(Icons.Default.Clear, stringResource(R.string.qd_settings_clear_custom_file))
                            }
                        }
                    }
                }

                AnimatedSettingsVisibility(visible = useCustomObsidianConfigPath) {
                OutlinedTextField(
                    value = obsidianConfigFolder,
                    onValueChange = onObsidianConfigFolderChange,
                    label = { Text(stringResource(R.string.qd_ob_config_folder)) },
                    supportingText = { Text(stringResource(R.string.qd_ob_config_folder_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = onPickObsidianFolder, enabled = vaultEnabled) {
                            Icon(Icons.Default.FolderOpen, stringResource(R.string.qd_settings_choose_folder))
                        }
                    },
                )
                }
                SettingsDivider()
                Button(onClick = { onConfigChange { copy(obsidianConfigFolder = obsidianConfigFolder.trim()) }; onReadObsidianConfig() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Folder, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.qd_settings_read_obsidian))
                }
                SettingsDivider()
                Text(
                    text = stringResource(R.string.qd_settings_config_path),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = SettingsContentInset),
                )
                val effectiveFolder = com.quickdaily.ObsidianConfigFolderPolicy.effectiveName(useCustomObsidianConfigPath, obsidianConfigFolder)
                val defaultConfigPath = "${vaultDisplayPath.trimEnd('/')}/$effectiveFolder/daily-notes.json"
                val configPathText = if (!useCustomObsidianConfigPath) {
                    defaultConfigPath
                } else if (obsidianConfigUri.isBlank()) {
                    context.getString(R.string.qd_settings_default_config_path, defaultConfigPath)
                } else {
                    val uri = Uri.parse(obsidianConfigUri)
                    UriUtil.documentUriToPath(context, uri)
                        ?: documentDisplayName(context, uri)
                        ?: obsidianConfigUri
                }
                Text(
                    text = configPathText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = SettingsContentInset),
                )
                if (obsidianMsg.isNotEmpty()) {
                    Text(obsidianMsg,
                        color = if (obsidianDetected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = SettingsContentInset),
                    )
                }
            }
        }

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.qd_settings_diary_config), style = MaterialTheme.typography.titleSmall)
                if (dailySynced) {
                    ObsidianConfigValue(stringResource(R.string.qd_settings_diary_folder), config.diaryFolder.ifEmpty { stringResource(R.string.qd_ob_root) })
                    ObsidianConfigValue(stringResource(R.string.qd_settings_diary_filename), config.dateFormat)
                    ObsidianConfigValue(stringResource(R.string.qd_settings_diary_template), config.templatePath.ifEmpty { stringResource(R.string.qd_ob_none) })
                } else {
                OutlinedTextField(
                    value = diaryFolder,
                    onValueChange = onDiaryFolderChange,
                    label = { Text(stringResource(R.string.qd_settings_diary_folder)) },
                    placeholder = { Text("Daily") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = onPickDiaryFolder) {
                            Icon(Icons.Default.FolderOpen, stringResource(R.string.qd_settings_choose_folder))
                        }
                    }
                )
                SettingsDivider()
                OutlinedTextField(
                    value = dateFormat,
                    onValueChange = onDateFormatChange,
                    label = { Text(stringResource(R.string.qd_settings_diary_filename)) },
                    placeholder = { Text("YYYY-MM-DD") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                SettingsDivider()
                OutlinedTextField(
                    value = templatePath,
                    onValueChange = onTemplatePathChange,
                    label = { Text(stringResource(R.string.qd_settings_diary_template)) },
                    placeholder = { Text(stringResource(R.string.qd_settings_diary_template_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Description, null, Modifier.size(20.dp)) },
                    trailingIcon = {
                        IconButton(onClick = onPickTemplate) {
                            Icon(Icons.Default.FileOpen, stringResource(R.string.qd_settings_choose_file))
                        }
                    }
                )

                }

                SettingsDivider()
                Text(
                    text = stringResource(R.string.qd_settings_today_diary_path, todayPath),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(horizontal = SettingsContentInset),
                )
            }
        }


        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.qd_settings_attachment_config), style = MaterialTheme.typography.titleSmall)
                DropdownSetting(
                    label = stringResource(R.string.qd_settings_image_naming),
                    selectedKey = config.imageNamingFormat,
                    options = namingOptions.map { it.key to stringResource(it.labelRes) },
                    onSelect = { onConfigChange { copy(imageNamingFormat = it) } }
                )
                AnimatedSettingsVisibility(visible = config.imageNamingFormat == "custom") {
                    OutlinedTextField(
                        value = config.imageCustomNamingFormat,
                        onValueChange = { onConfigChange { copy(imageCustomNamingFormat = it) } },
                        label = { Text(stringResource(R.string.qd_settings_custom_naming)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { onConfigChange { copy(imageCustomNamingFormat = "yyyy-MM-dd_HHmmss_{filename}{ext}") } }) {
                                Icon(Icons.Default.Refresh, stringResource(R.string.qd_settings_reset_default_short))
                            }
                        }
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.qd_settings_placeholders),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    val clipboard = context.getSystemService(android.content.ClipboardManager::class.java)
                    val tokens = listOf(
                        "{filename}" to stringResource(R.string.qd_settings_token_filename),
                        "{ext}" to stringResource(R.string.qd_settings_token_extension),
                        "yyyy" to stringResource(R.string.qd_settings_token_year),
                        "MM" to stringResource(R.string.qd_settings_token_month),
                        "dd" to stringResource(R.string.qd_settings_token_day),
                        "HH" to stringResource(R.string.qd_settings_token_hour),
                        "mm" to stringResource(R.string.qd_settings_token_minute),
                        "ss" to stringResource(R.string.qd_settings_token_second)
                    )
                    Column {
                        tokens.forEach { (token, desc) ->
                            Text(
                                text = "$token - $desc",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        try {
                                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText(token, token))
                                            android.widget.Toast.makeText(
                                                context,
                                                context.getString(R.string.qd_settings_copied_token, token),
                                                android.widget.Toast.LENGTH_SHORT,
                                            ).show()
                                        } catch (_: Exception) { }
                                    }
                            )
                        }
                    }
                }
                SettingsDivider()
                if (appSynced) {
                    ObsidianConfigValue(stringResource(R.string.qd_settings_image_link), if (config.imageLinkFormat == "obsidian_wikilink") "Wikilink" else "Markdown")
                    ObsidianConfigValue(stringResource(R.string.qd_ob_link_path), stringResource(when (config.linkPathFormat) {
                        "relative" -> R.string.qd_ob_relative
                        "shortest" -> R.string.qd_ob_shortest
                        else -> R.string.qd_ob_absolute
                    }))
                    ObsidianConfigValue(stringResource(R.string.qd_settings_attachment_folder), when {
                        config.imageStoragePath.isEmpty() -> stringResource(R.string.qd_ob_root)
                        config.imageStoragePath == "." || config.imageStoragePath == "./" -> stringResource(R.string.qd_ob_same_folder)
                        config.imageStoragePath.startsWith("./") -> stringResource(R.string.qd_ob_subfolder, config.imageStoragePath.removePrefix("./").trimEnd('/'))
                        else -> config.imageStoragePath
                    })
                } else {
                DropdownSetting(
                    label = stringResource(R.string.qd_settings_image_link),
                    selectedKey = config.imageLinkFormat,
                    options = linkOptions.map { it.first to stringResource(it.second) },
                    onSelect = { onConfigChange { copy(imageLinkFormat = it) } }
                )
                SettingsDivider()
                OutlinedTextField(
                    value = imageStoragePath,
                    onValueChange = onImageStoragePathChange,
                    label = { Text(stringResource(R.string.qd_settings_attachment_folder)) },
                    placeholder = { Text(stringResource(R.string.qd_settings_attachment_folder_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.PhotoLibrary, null, Modifier.size(20.dp)) },
                    trailingIcon = {
                        IconButton(onClick = onPickImageStorage) {
                            Icon(Icons.Default.FolderOpen, stringResource(R.string.qd_settings_choose_folder))
                        }
                    }
                )
                }
                val exampleName = when (config.imageNamingFormat) {
                    "original" -> "image.jpg"
                    "timestamp_original" -> com.quickdaily.util.DateUtil.todayStr("YYYY-MM-DD") + "_" + (if (config.timestampFormat.contains("seconds")) com.quickdaily.util.DateUtil.nowTimeSecondsStr() else com.quickdaily.util.DateUtil.nowTimeStr()) + "_image.jpg"
                    "custom" -> { val f = config.imageCustomNamingFormat.ifEmpty { "image.jpg" }; f.replace("{filename}", "image").replace("{ext}", ".jpg") }
                    else -> "image.jpg"
                }
                val exampleDir = when {
                    imageStoragePath.isBlank() || imageStoragePath == "/" -> ""
                    imageStoragePath == "." || imageStoragePath == "./" -> diaryFolder.trim('/')
                    imageStoragePath.startsWith("./") -> listOf(
                        diaryFolder.trim('/'),
                        imageStoragePath.removePrefix("./").trim('/'),
                    ).filter(String::isNotBlank).joinToString("/")
                    else -> imageStoragePath.trim('/')
                }
                SettingsDivider()
                Text(
                    text = stringResource(R.string.qd_settings_attachment_example, vaultDisplayPath, exampleDir, exampleName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(horizontal = SettingsContentInset),
                )
            }
        }
        Button(onClick = { onConfigChange { copy(obsidianConfigFolder = obsidianConfigFolder.trim()) }; onSave() }, modifier = Modifier.fillMaxWidth(), enabled = vaultEnabled) {
            Icon(Icons.Default.Check, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.qd_settings_save_return))
        }
    }
}

@Composable
private fun ObsidianConfigValue(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = SettingsContentInset).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

// ══════════════════════════════════════════════════════════
// Tab 2: Editor Settings
// ══════════════════════════════════════════════════════════

@Composable
private fun AnchorTextDialog(
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 560.dp)
                .heightIn(max = 520.dp)
                .imePadding(),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.qd_settings_anchor_dialog), style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(stringResource(R.string.qd_settings_anchor_text)) },
                    supportingText = { Text(stringResource(R.string.qd_settings_anchor_help)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 8,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.qd_common_cancel)) }
                    TextButton(onClick = onSave) { Text(stringResource(R.string.qd_common_save)) }
                    TextButton(onClick = onReset) { Text(stringResource(R.string.qd_common_reset)) }
                }
            }
        }
    }
}

@Composable
private fun HiddenTextDialog(
    rows: List<HiddenTextDraftRow>,
    onRowsChange: (List<HiddenTextDraftRow>) -> Unit,
    onAdd: () -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    val listScrollState = rememberScrollState()
    var previousRowCount by remember { mutableIntStateOf(rows.size) }
    LaunchedEffect(rows.size) {
        if (rows.size > previousRowCount) {
            withFrameNanos { }
            listScrollState.animateScrollTo(listScrollState.maxValue)
        }
        previousRowCount = rows.size
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 560.dp)
                .imePadding()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val maxDialogHeight = maxHeight.coerceAtMost(640.dp)
            val compactLayout = maxDialogHeight < 320.dp
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxDialogHeight),
                shape = MaterialTheme.shapes.extraLarge,
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!compactLayout) {
                        Text(
                            stringResource(R.string.qd_settings_hidden_dialog),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(listScrollState),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (compactLayout) {
                            Text(
                                stringResource(R.string.qd_settings_hidden_dialog),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                        Text(
                            stringResource(R.string.qd_settings_hidden_help),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        rows.forEachIndexed { index, row ->
                            key(row.id) {
                                val deleteLabel = stringResource(R.string.qd_settings_delete_hidden_item, index + 1)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    OutlinedTextField(
                                        value = row.text,
                                        onValueChange = { value ->
                                            onRowsChange(
                                                rows.map { current ->
                                                    if (current.id == row.id) current.copy(text = value) else current
                                                },
                                            )
                                        },
                                        label = { Text(stringResource(R.string.qd_settings_hidden_item, index + 1)) },
                                        modifier = Modifier.weight(1f),
                                        minLines = 2,
                                        maxLines = 5,
                                    )
                                    IconButton(
                                        onClick = { onDelete(row.id) },
                                        modifier = Modifier
                                            .padding(top = 8.dp)
                                            .size(48.dp)
                                            .semantics {
                                                contentDescription = deleteLabel
                                            },
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                        )
                                    }
                                }
                            }
                        }
                        if (rows.isEmpty()) {
                            Text(
                                stringResource(R.string.qd_settings_no_hidden_items),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (compactLayout) {
                            OutlinedButton(
                                onClick = onAdd,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.qd_settings_add_one))
                            }
                        }
                    }
                    if (!compactLayout) {
                        OutlinedButton(
                            onClick = onAdd,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.qd_settings_add_one))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    ) {
                        TextButton(onClick = onDismiss) { Text(stringResource(R.string.qd_common_cancel)) }
                        Button(onClick = onSave) { Text(stringResource(R.string.qd_common_save)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompletionTimestampDialog(
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 560.dp)
                .imePadding(),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.qd_settings_timestamp_dialog), style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(stringResource(R.string.qd_settings_completion_timestamp)) },
                    supportingText = {
                        Text(stringResource(R.string.qd_settings_timestamp_help))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.qd_common_cancel)) }
                    TextButton(onClick = onSave) { Text(stringResource(R.string.qd_common_save)) }
                    TextButton(onClick = onReset) { Text(stringResource(R.string.qd_common_reset)) }
                }
            }
        }
    }
}

@Composable
private fun CompletionTimestampSetting(
    enabled: Boolean,
    format: String,
    onEnabledChange: (Boolean) -> Unit,
    onFormatChange: (String) -> Unit,
) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf(format) }
    val editTimestampDescription = stringResource(R.string.qd_settings_timestamp_edit)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
                .clickable {
                    draft = format
                    dialogOpen = true
                }
                .semantics {
                    contentDescription = editTimestampDescription
                },
        ) {
            Text(stringResource(R.string.qd_settings_completion_timestamp_title), style = MaterialTheme.typography.bodyLarge)
            Text(
                if (enabled) {
                    stringResource(R.string.qd_settings_timestamp_enabled, format)
                } else {
                    stringResource(R.string.qd_settings_timestamp_disabled)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onEnabledChange,
        )
    }

    if (dialogOpen) {
        CompletionTimestampDialog(
            value = draft,
            onValueChange = { draft = it },
            onDismiss = { dialogOpen = false },
            onSave = {
                onFormatChange(TaskCompletionTimestampPolicy.normalizeFormat(draft))
                dialogOpen = false
            },
            onReset = { draft = TaskCompletionTimestampPolicy.DEFAULT_FORMAT },
        )
    }
}

@Composable
private fun TimestampPreviewSection(
    timestampFormat: String,
    addAnchorIfMissing: Boolean,
    anchorText: String,
    focusNonce: Int,
) {
    val requester = remember { BringIntoViewRequester() }
    val focusProgress = remember { Animatable(0f) }
    val motionPolicy = LocalQuickDailyMotion.current
    // The nonce survives tab switches through rememberSaveable. Initialize the
    // local guard from the restored value so re-entering this tab does not
    // replay an old focus animation; only a genuinely incremented nonce is a
    // new request.
    var lastHandledFocusNonce by remember { mutableIntStateOf(focusNonce) }
    LaunchedEffect(focusNonce) {
        if (focusNonce == lastHandledFocusNonce) return@LaunchedEffect
        lastHandledFocusNonce = focusNonce
        withFrameNanos { }
        requester.bringIntoView()
        if (motionPolicy.reducedMotion) {
            focusProgress.snapTo(0f)
        } else {
            focusProgress.snapTo(0f)
            focusProgress.animateTo(1f, animationSpec = tween(durationMillis = 360))
            focusProgress.animateTo(0f, animationSpec = tween(durationMillis = 1140))
        }
    }

    val sampleText = stringResource(R.string.qd_settings_sample_text)
    val previewText = remember(timestampFormat, addAnchorIfMissing, anchorText, sampleText) {
        if (timestampFormat == "none") {
            ""
        } else {
            val now = DateUtil.nowTimeStr()
            val nowSec = DateUtil.nowTimeSecondsStr()
            buildString {
                if (addAnchorIfMissing && anchorText.isNotBlank()) {
                    appendLine(anchorText)
                }
                append(when (timestampFormat) {
                    "time_only" -> "$now $sampleText"
                    "time_only_seconds" -> "$nowSec $sampleText"
                    "list" -> "- $sampleText"
                    "ordered" -> "1. $sampleText"
                    "list_time" -> "- $now $sampleText"
                    "list_time_seconds" -> "- $nowSec $sampleText"
                    "date_time" -> "${DateUtil.nowDateTimeChineseStr()} $sampleText"
                    "list_date_time" -> "- ${DateUtil.nowDateTimeChineseStr()} $sampleText"
                    else -> "- $sampleText"
                })
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester)
            .border(
                BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f * focusProgress.value),
                ),
                shape = MaterialTheme.shapes.small,
            )
            .padding(horizontal = SettingsContentInset, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
                        Text(stringResource(R.string.qd_settings_timestamp_example), style = MaterialTheme.typography.labelSmall)
        if (timestampFormat == "none") {
            Text(
                stringResource(R.string.qd_settings_timestamp_off),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                previewText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StructuredEditorSettingsTab(
    vaultPath: String,
    configState: State<DiaryConfig>,
    anchorText: String,
    onAnchorTextChange: (String) -> Unit,
    onConfigChange: OnConfigChange,
    onHiddenTextsSave: (List<String>) -> Unit,
    onRefreshWikilinkIndex: () -> Unit,
    onSave: () -> Unit,
    isActive: Boolean,
) {
    val config by configState
    val wikilinkIndex by if (isActive) {
        WikilinkIndexRepository.indexState.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf(WikilinkIndexState()) }
    }
    var anchorDialogOpen by rememberSaveable { mutableStateOf(false) }
    var anchorDraft by rememberSaveable { mutableStateOf(anchorText) }
    var hiddenDialogOpen by rememberSaveable { mutableStateOf(false) }
    var hiddenDraft by rememberSaveable(stateSaver = HiddenTextDraftListSaver) {
        mutableStateOf<List<HiddenTextDraftRow>>(emptyList())
    }
    var nextHiddenRowId by rememberSaveable { mutableLongStateOf(0L) }
    var timestampPreviewFocusNonce by rememberSaveable { mutableIntStateOf(0) }

    fun openHiddenDialog() {
        hiddenDraft = config.hiddenDisplayTexts
            .map { text -> HiddenTextDraftRow(nextHiddenRowId++, text) }
            .ifEmpty { listOf(HiddenTextDraftRow(nextHiddenRowId++, "")) }
        hiddenDialogOpen = true
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CollapsibleSettingsSection(stringResource(R.string.qd_settings_editor)) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        CompactDropdownSetting(
                            label = stringResource(R.string.qd_settings_home_entry),
                            supportingText = stringResource(R.string.qd_settings_home_entry_help),
                            selectedKey = config.homeEntryMode,
                            options = HomeEntryMode.entries.map { it.key to stringResource(it.labelRes) },
                            onSelect = { key -> onConfigChange { copy(homeEntryMode = key) } },
                        )
                        SettingsDivider(modifier = Modifier.padding(vertical = 8.dp))
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_filter_frontmatter)) },
                            supportingContent = {
                                Text(
                                    settingSwitchDescription(
                                        enabled = config.filterFrontmatter,
                                        enabledText = stringResource(R.string.qd_settings_filter_enabled),
                                        disabledText = stringResource(R.string.qd_settings_filter_disabled),
                                    ),
                                )
                            },
                            trailingContent = {
                                Switch(
                                    checked = config.filterFrontmatter,
                                    onCheckedChange = { enabled -> onConfigChange { copy(filterFrontmatter = enabled) } },
                                )
                            },
                        )
                        SettingsDivider()
                        EditorToolbarSettingsEntry(config = config, onConfigChange = onConfigChange)
                        SettingsDivider()
                        ListItem(
                            modifier = Modifier.clickable(
                                role = Role.Button,
                                onClickLabel = stringResource(R.string.qd_settings_hidden_dialog),
                                onClick = ::openHiddenDialog,
                            ),
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_hidden_dialog)) },
                            supportingContent = {
                                Text(
                                    if (config.hiddenDisplayTexts.isEmpty()) {
                                        stringResource(R.string.qd_settings_hidden_not_set)
                                    } else {
                                        stringResource(R.string.qd_settings_hidden_set_count, config.hiddenDisplayTexts.size)
                                    },
                                )
                            },
                            trailingContent = {
                                IconButton(onClick = ::openHiddenDialog) {
                                    Icon(Icons.Default.EditNote, contentDescription = stringResource(R.string.qd_settings_hidden_dialog))
                                }
                            },
                        )
                        SettingsDivider()
                        ListItem(
                            modifier = Modifier.clickable(
                                enabled = vaultPath.isNotBlank() && !wikilinkIndex.loading,
                                role = Role.Button,
                                onClickLabel = stringResource(R.string.qd_settings_refresh_index),
                                onClick = onRefreshWikilinkIndex,
                            ),
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_index_title)) },
                            supportingContent = {
                                Text(
                                    when {
                                        vaultPath.isBlank() -> stringResource(R.string.qd_settings_index_vault_required)
                                        wikilinkIndex.rootPath == vaultPath && wikilinkIndex.loading -> stringResource(R.string.qd_settings_index_scanning)
                                        wikilinkIndex.rootPath == vaultPath && wikilinkIndex.error != null -> wikilinkIndex.error!!
                                        wikilinkIndex.rootPath == vaultPath && wikilinkIndex.indexed && wikilinkIndex.tagsIndexed ->
                                            stringResource(
                                                R.string.qd_settings_index_summary_full,
                                                wikilinkIndex.entries.size,
                                                wikilinkIndex.aliasCount,
                                                wikilinkIndex.tags.size,
                                            )
                                        wikilinkIndex.rootPath == vaultPath && wikilinkIndex.indexed ->
                                            stringResource(
                                                R.string.qd_settings_index_summary_without_tags,
                                                wikilinkIndex.entries.size,
                                                wikilinkIndex.aliasCount,
                                            )
                                        else -> stringResource(R.string.qd_settings_index_not_refreshed)
                                    }
                                )
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = onRefreshWikilinkIndex,
                                    enabled = vaultPath.isNotBlank() && !wikilinkIndex.loading,
                                ) { Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.qd_settings_refresh_index)) }
                            },
                        )
                    }
                }
            }

            CollapsibleSettingsSection(stringResource(R.string.qd_settings_floating)) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_enter_to_save)) },
                            supportingContent = {
                                Text(
                                    settingSwitchDescription(
                                        enabled = config.enterToSave,
                                        enabledText = stringResource(R.string.qd_settings_enter_to_save_enabled),
                                        disabledText = stringResource(R.string.qd_settings_enter_to_save_disabled),
                                    ),
                                )
                            },
                            trailingContent = { Switch(config.enterToSave, { onConfigChange { copy(enterToSave = it) } }) },
                        )
                        SettingsDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_open_obsidian_after_save)) },
                            supportingContent = {
                                Text(
                                    settingSwitchDescription(
                                        enabled = config.openObsidianAfterFloatingSave,
                                        enabledText = stringResource(R.string.qd_settings_open_obsidian_enabled),
                                        disabledText = stringResource(R.string.qd_settings_open_obsidian_disabled),
                                    ),
                                )
                            },
                            trailingContent = {
                                Switch(config.openObsidianAfterFloatingSave, { onConfigChange { copy(openObsidianAfterFloatingSave = it) } })
                            },
                        )
                        SettingsDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_save_draft_on_exit)) },
                            supportingContent = {
                                Text(
                                    if (config.saveDraftOnFloatingClose) {
                                        stringResource(R.string.qd_settings_save_draft_enabled)
                                    } else {
                                        stringResource(R.string.qd_settings_save_draft_disabled)
                                    },
                                )
                            },
                            trailingContent = {
                                Switch(config.saveDraftOnFloatingClose, { onConfigChange { copy(saveDraftOnFloatingClose = it) } })
                            },
                        )
                        SettingsDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_system_sidebar)) },
                            supportingContent = {
                                Text(
                                    settingSwitchDescription(
                                        enabled = config.systemSidebarSupport,
                                        enabledText = stringResource(R.string.qd_settings_system_sidebar_enabled),
                                        disabledText = stringResource(R.string.qd_settings_system_sidebar_disabled),
                                    ),
                                )
                            },
                            trailingContent = {
                                Switch(config.systemSidebarSupport, { onConfigChange { copy(systemSidebarSupport = it) } })
                            },
                        )
                    }
                }
            }

            CollapsibleSettingsSection(stringResource(R.string.qd_settings_timestamp_section)) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CompactDropdownSetting(
                            label = stringResource(R.string.qd_settings_timestamp_format),
                            supportingText = stringResource(R.string.qd_settings_timestamp_format_help),
                            selectedKey = config.timestampFormat,
                            options = timestampOptions.map { it.key to stringResource(it.labelRes) },
                            onSelect = { key ->
                                onConfigChange { copy(timestampFormat = key) }
                                timestampPreviewFocusNonce++
                            },
                        )
                        SettingsDivider()
                        CompactDropdownSetting(
                            label = stringResource(R.string.qd_settings_timestamp_order),
                            supportingText = stringResource(R.string.qd_settings_timestamp_order_help),
                            selectedKey = config.timestampOrder,
                            options = timestampOrderOptions.map { it.first to stringResource(it.second) },
                            onSelect = { key ->
                                onConfigChange { copy(timestampOrder = key) }
                                timestampPreviewFocusNonce++
                            },
                        )
                        SettingsDivider()
                        ListItem(
                            modifier = Modifier.clickable(
                                role = Role.Button,
                                onClickLabel = stringResource(R.string.qd_settings_anchor_dialog),
                                onClick = {
                                    anchorDraft = anchorText
                                    anchorDialogOpen = true
                                },
                            ),
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_anchor_text)) },
                            supportingContent = { Text(stringResource(R.string.qd_settings_current_anchor, anchorText)) },
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        anchorDraft = anchorText
                                        anchorDialogOpen = true
                                    },
                                ) {
                                    Icon(Icons.Default.EditNote, contentDescription = stringResource(R.string.qd_settings_anchor_dialog))
                                }
                            },
                        )
                        if (anchorDialogOpen) {
                            AnchorTextDialog(
                                value = anchorDraft,
                                onValueChange = { anchorDraft = it },
                                onDismiss = { anchorDialogOpen = false },
                                onSave = {
                                    onAnchorTextChange(anchorDraft)
                                    anchorDialogOpen = false
                                    timestampPreviewFocusNonce++
                                },
                                onReset = { anchorDraft = DEFAULT_ANCHOR_TEXT },
                            )
                        }
                        SettingsDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_auto_anchor)) },
                            supportingContent = {
                                Text(
                                    settingSwitchDescription(
                                        enabled = config.addAnchorIfMissing,
                                        enabledText = stringResource(R.string.qd_settings_auto_anchor_enabled),
                                        disabledText = stringResource(R.string.qd_settings_auto_anchor_disabled),
                                    ),
                                )
                            },
                            trailingContent = {
                                Switch(
                                    checked = config.addAnchorIfMissing,
                                    onCheckedChange = {
                                        onConfigChange { copy(addAnchorIfMissing = it) }
                                        timestampPreviewFocusNonce++
                                    },
                                )
                            },
                        )
                        SettingsDivider()
                        TimestampPreviewSection(
                            timestampFormat = config.timestampFormat,
                            addAnchorIfMissing = config.addAnchorIfMissing,
                            anchorText = anchorText,
                            focusNonce = timestampPreviewFocusNonce,
                        )
                    }
                }
            }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.qd_settings_save_return))
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (hiddenDialogOpen) {
        HiddenTextDialog(
            rows = hiddenDraft,
            onRowsChange = { hiddenDraft = it },
            onAdd = {
                hiddenDraft = hiddenDraft + HiddenTextDraftRow(nextHiddenRowId++, "")
            },
            onDelete = { id ->
                hiddenDraft = hiddenDraft.filterNot { it.id == id }
            },
            onDismiss = { hiddenDialogOpen = false },
            onSave = {
                onHiddenTextsSave(hiddenDraft.map(HiddenTextDraftRow::text))
                hiddenDialogOpen = false
            },
        )
    }
}


@Composable
private fun EditorToolbarSettingsEntry(
    config: DiaryConfig,
    onConfigChange: OnConfigChange,
) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }

    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(
            role = Role.Button,
            onClickLabel = stringResource(R.string.qd_settings_toolbar_open),
            onClick = { dialogOpen = true },
        ),
        headlineContent = { Text(stringResource(R.string.qd_settings_toolbar_edit)) },
        supportingContent = {
            Text(pluralStringResource(R.plurals.qd_toolbar_visible_count, config.toolbarVisible.size, config.toolbarVisible.size))
        },
        trailingContent = {
            Icon(Icons.Default.Tune, contentDescription = stringResource(R.string.qd_settings_toolbar_open))
        },
    )

    if (dialogOpen) {
        EditorToolbarSettingsDialog(
            config = config,
            onConfigChange = onConfigChange,
            onDismiss = { dialogOpen = false },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EditorToolbarSettingsDialog(
    config: DiaryConfig,
    onConfigChange: OnConfigChange,
    onDismiss: () -> Unit,
) {
    var order by remember(config.toolbarOrder) {
        mutableStateOf(EditorToolbarPolicy.normalizeOrder(config.toolbarOrder).mapNotNull(EditorToolbarAction::fromId))
    }
    var visible by remember(config.toolbarVisible) {
        mutableStateOf(EditorToolbarPolicy.normalizeVisible(config.toolbarVisible))
    }
    val scrollState = rememberScrollState()
    val itemTops = remember { mutableStateMapOf<String, Int>() }
    val itemHeights = remember { mutableStateMapOf<String, Int>() }
    var draggedId by remember { mutableStateOf<String?>(null) }
    var draggedOffset by remember { mutableFloatStateOf(0f) }
    var draggedStartTop by remember { mutableIntStateOf(0) }
    var draggedHeight by remember { mutableIntStateOf(0) }
    val latestOrder by rememberUpdatedState(order)

    val latestVisible by rememberUpdatedState(visible)
    val visiblePositions = remember(order, visible) {
        EditorToolbarPolicy.visiblePositions(order, visible)
    }

    fun saveToolbarConfig(
        nextOrder: List<EditorToolbarAction> = order,
        nextVisible: Set<String> = visible,
    ) {
        onConfigChange {
            copy(
                toolbarOrder = nextOrder.map { it.id },
                toolbarVisible = nextVisible,
            )
        }
    }

    fun commitVisibility(nextVisible: Set<String>) {
        visible = nextVisible
        saveToolbarConfig(nextOrder = order, nextVisible = nextVisible)
    }

    fun dropOrder(): List<EditorToolbarAction> {
        val currentDraggedId = draggedId ?: return latestOrder
        val draggedCenter = draggedStartTop + draggedOffset + draggedHeight / 2f
        val candidates = latestOrder
            .filter { it.id != currentDraggedId }
            .mapNotNull { action ->
                val top = itemTops[action.id] ?: return@mapNotNull null
                val height = itemHeights[action.id] ?: return@mapNotNull null
                action to (top + height / 2f)
            }
        val targetInfo = if (draggedOffset >= 0f) {
            candidates.lastOrNull { draggedCenter > it.second }
        } else {
            candidates.firstOrNull { draggedCenter < it.second }
        } ?: return latestOrder
        return EditorToolbarPolicy.move(
            latestOrder,
            draggedId = currentDraggedId,
            targetId = targetInfo.first.id,
        )
    }

    fun finishDrag(commitOrder: Boolean) {
        val finalOrder = if (commitOrder) dropOrder() else latestOrder
        if (commitOrder) {
            order = finalOrder
        }
        val finalVisible = latestVisible
        draggedId = null
        draggedOffset = 0f
        saveToolbarConfig(nextOrder = finalOrder, nextVisible = finalVisible)
    }

    fun resetToolbarConfig() {
        val defaultOrder = EditorToolbarPolicy.defaultOrder
        val defaultVisible = EditorToolbarPolicy.defaultVisible
        draggedId = null
        draggedOffset = 0f
        order = defaultOrder
        visible = defaultVisible
        saveToolbarConfig(nextOrder = defaultOrder, nextVisible = defaultVisible)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f).fillMaxHeight(0.82f),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(R.string.qd_settings_toolbar_edit), style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.qd_common_close))
                    }
                }
                Text(
                    stringResource(R.string.qd_settings_toolbar_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    order.forEach { action ->
                        key(action.id) {
                            val isDragging = draggedId == action.id
                            ListItem(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coordinates ->
                                        itemTops[action.id] = coordinates.positionInParent().y.roundToInt()
                                        itemHeights[action.id] = coordinates.size.height
                                    }
                                    // Avoid placement animation during reordering; combining it with
                                    // the dragged offset can leave a stale item layer behind.
                                    .zIndex(if (isDragging) 1f else 0f)
                                    .offset { IntOffset(0, if (isDragging) draggedOffset.roundToInt() else 0) },
                                leadingContent = {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .pointerInput(action.id) {
                                                detectDragGesturesAfterLongPress(
                                                    onDragStart = {
                                                        draggedId = action.id
                                                        draggedOffset = 0f
                                                        draggedStartTop = itemTops[action.id] ?: 0
                                                        draggedHeight = itemHeights[action.id] ?: 0
                                                    },
                                                    onDragCancel = {
                                                        finishDrag(commitOrder = false)
                                                    },
                                                    onDragEnd = {
                                                        finishDrag(commitOrder = true)
                                                    },
                                                    onDrag = { change, amount ->
                                                        change.consume()
                                                        if (draggedId != action.id) return@detectDragGesturesAfterLongPress
                                                        draggedOffset += amount.y
                                                    },
                                                )
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DragHandle,
                                            contentDescription = stringResource(R.string.qd_settings_toolbar_drag),
                                        )
                                    }
                                },
                                headlineContent = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        EditorToolbarActionIcon(
                                            action = action,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Text(stringResource(action.labelRes))
                                    }
                                },
                                supportingContent = {
                                    Text(
                                        when (val position = visiblePositions[action.id]) {
                                            null -> stringResource(R.string.qd_settings_toolbar_hidden)
                                            1 -> stringResource(R.string.qd_settings_toolbar_position_first)
                                            else -> stringResource(R.string.qd_settings_toolbar_position, position)
                                        }
                                    )
                                },
                                trailingContent = {
                                    Switch(
                                        checked = action.id in visible,
                                        onCheckedChange = { checked ->
                                            val nextVisible = if (checked) visible + action.id else visible - action.id
                                            commitVisibility(nextVisible)
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(onClick = { resetToolbarConfig() }) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.qd_common_reset))
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════
// Tab 3: Widgets & Shortcuts
// ══════════════════════════════════════════════════════════

private fun requestPinWidget(
    context: android.content.Context,
    provider: Class<*>,
    requestCode: Int,
) {
    try {
        val manager = android.appwidget.AppWidgetManager.getInstance(context)
        val component = android.content.ComponentName(context, provider)
        if (manager.isRequestPinAppWidgetSupported) {
            val callback = android.app.PendingIntent.getBroadcast(
                context,
                requestCode,
                Intent(context, ShortcutPinResultReceiver::class.java)
                    .setAction(ShortcutPinResultReceiver.ACTION_PIN_SUCCEEDED),
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
            )
            manager.requestPinAppWidget(component, null, callback)
        } else {
            context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
        }
    } catch (_: Exception) {
        context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
    }
}

@Composable
private fun WidgetPinEntry(
    title: String,
    icon: Painter,
    provider: Class<*>,
    requestCode: Int,
    context: android.content.Context,
    refreshKey: Int,
) {
    val manager = remember(context) { android.appwidget.AppWidgetManager.getInstance(context) }
    val component = remember(provider) { android.content.ComponentName(context, provider) }
    val added = remember(component, refreshKey) { manager.getAppWidgetIds(component).isNotEmpty() }
    val status = when {
        added -> stringResource(R.string.qd_settings_widget_added)
        !manager.isRequestPinAppWidgetSupported -> stringResource(R.string.qd_settings_widget_unsupported)
        else -> stringResource(R.string.qd_settings_widget_not_added)
    }
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { Icon(painter = icon, contentDescription = null) },
        headlineContent = { Text(title) },
        supportingContent = {
            Text(status, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        },
        trailingContent = {
            OutlinedButton(
                onClick = { requestPinWidget(context, provider, requestCode) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text(stringResource(R.string.qd_settings_add_to_home)) }
        },
    )
}

@Composable
private fun StructuredWidgetsTab(
    configState: State<DiaryConfig>,
    onConfigChange: OnConfigChange,
    context: android.content.Context,
    onSave: () -> Unit,
) {
    val config by configState
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var widgetStatusRefreshKey by remember { mutableIntStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) widgetStatusRefreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CollapsibleSettingsSection(stringResource(R.string.qd_settings_task_widget)) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        CompactDropdownSetting(
                            label = stringResource(R.string.qd_settings_completion_sound),
                            supportingText = stringResource(R.string.qd_settings_completion_sound_help),
                            selectedKey = config.taskCompletionSoundMode,
                            options = TaskCompletionSoundMode.entries.map { it.key to stringResource(it.labelRes) },
                            onSelect = { key ->
                                val mode = TaskCompletionSoundMode.fromKey(key)
                                onConfigChange { copy(taskCompletionSoundMode = mode.key) }
                                TaskCompletionSoundPolicy.preview(context, mode)
                            },
                        )
                        SettingsDivider(modifier = Modifier.padding(vertical = 8.dp))
                        CompletionTimestampSetting(
                            enabled = config.taskCompletionTimestamp,
                            format = config.taskCompletionTimestampFormat,
                            onEnabledChange = { enabled ->
                                onConfigChange { copy(taskCompletionTimestamp = enabled) }
                            },
                            onFormatChange = { format ->
                                onConfigChange { copy(taskCompletionTimestampFormat = format) }
                            },
                        )
                        SettingsDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_group_by_date)) },
                            supportingContent = {
                                Text(
                                    if (config.taskGroupByDate) {
                                        stringResource(R.string.qd_settings_group_by_date_enabled)
                                    } else {
                                        stringResource(R.string.qd_settings_group_by_date_disabled)
                                    },
                                )
                            },
                            trailingContent = {
                                Switch(
                                    checked = config.taskGroupByDate,
                                    onCheckedChange = { onConfigChange { copy(taskGroupByDate = it) } },
                                )
                            },
                        )
                        SettingsDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_show_completed)) },
                            supportingContent = {
                                Text(
                                    settingSwitchDescription(
                                        enabled = config.taskShowCompleted,
                                        enabledText = stringResource(R.string.qd_settings_show_completed_enabled),
                                        disabledText = stringResource(R.string.qd_settings_show_completed_disabled),
                                    ),
                                )
                            },
                            trailingContent = {
                                Switch(config.taskShowCompleted, { onConfigChange { copy(taskShowCompleted = it) } })
                            },
                        )
                        SettingsDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(R.string.qd_settings_show_full_content)) },
                            supportingContent = {
                                Text(
                                    settingSwitchDescription(
                                        enabled = config.taskShowFullContent,
                                        enabledText = stringResource(R.string.qd_settings_show_full_content_enabled),
                                        disabledText = stringResource(R.string.qd_settings_show_full_content_disabled),
                                    ),
                                )
                            },
                            trailingContent = {
                                Switch(config.taskShowFullContent, { onConfigChange { copy(taskShowFullContent = it) } })
                            },
                        )
                    }
                }
            }

            CollapsibleSettingsSection(stringResource(R.string.qd_settings_quick_add_widgets)) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.qd_settings_widgets), style = MaterialTheme.typography.titleSmall)
                        WidgetPinEntry(stringResource(R.string.qd_read_widget_label), painterResource(WidgetIconCatalog.note), QuickDailyReadWidget::class.java, 1, context, widgetStatusRefreshKey)
                        SettingsDivider()
                        WidgetPinEntry(stringResource(R.string.qd_task_widget_label), painterResource(WidgetIconCatalog.task), TaskWidget::class.java, 3, context, widgetStatusRefreshKey)
                        SettingsDivider()
                        WidgetPinEntry(stringResource(R.string.qd_quicknote_widget_label), painterResource(WidgetIconCatalog.quickEntry), QuickNoteWidget::class.java, 2, context, widgetStatusRefreshKey)
                    }
                }
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.qd_settings_shortcuts), style = MaterialTheme.typography.titleSmall)
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = {
                                Icon(
                                    painter = painterResource(WidgetIconCatalog.quickEntry),
                                    contentDescription = null,
                                )
                            },
                            headlineContent = { Text(stringResource(R.string.qd_settings_quick_capture_icon)) },
                            trailingContent = {
                                OutlinedButton(
                                    onClick = { ShortcutHelper.pinShortcutToDesktop(context) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) { Text(stringResource(R.string.qd_settings_add_to_home)) }
                            },
                        )
                    }
                }
            }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.qd_settings_save_return))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun WidgetsTab(
    widgetImageUri: String,
    configState: State<DiaryConfig>,
    onConfigChange: OnConfigChange,
    context: android.content.Context,
    onPickImage: () -> Unit,
    onResetImage: () -> Unit,
    onSave: () -> Unit,
    isActive: Boolean,
    appearanceOnly: Boolean = false,
    embedded: Boolean = false,
    showHeading: Boolean = true,
) {
    val config by configState
    var previewBitmap by remember(widgetImageUri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(widgetImageUri, isActive) {
        previewBitmap = null
        if (isActive && widgetImageUri.isNotEmpty()) {
            val startedAt = SystemClock.elapsedRealtime()
            BetaLogger.log("Settings/PageWork", "page=widgets work=image_decode start")
            previewBitmap = withContext(Dispatchers.IO) {
                runCatching {
                    val path = widgetImageUri.removePrefix("file://")
                    BitmapFactory.decodeFile(path)
                }.getOrNull()
            }
            BetaLogger.log(
                "Settings/PageWork",
                "page=widgets work=image_decode end durationMs=${SystemClock.elapsedRealtime() - startedAt} loaded=${previewBitmap != null}",
            )
        }
    }
    var appearanceStyle by remember(config.widgetStyle) { mutableStateOf(config.widgetStyle) }
    var appearanceColor by remember(config.widgetBackgroundColor) { mutableLongStateOf(config.widgetBackgroundColor) }
    var appearanceOpacity by remember(config.widgetOpacity) { mutableIntStateOf(config.widgetOpacity) }
    fun commitAppearance() {
        onConfigChange {
            copy(
                widgetStyle = appearanceStyle,
                widgetBackgroundColor = appearanceColor,
                widgetOpacity = appearanceOpacity,
            )
        }
    }
    Column(
        modifier = (if (embedded) Modifier.fillMaxWidth() else Modifier.fillMaxSize().verticalScroll(rememberScrollState()))
            .padding(if (embedded) 0.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showHeading) {
            Text(
                stringResource(if (appearanceOnly) R.string.qd_settings_widget_appearance else R.string.qd_settings_widget_quick_add_heading),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        if (appearanceOnly) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.qd_settings_widget_background), style = MaterialTheme.typography.titleSmall)
                CompactDropdownSetting(
                    label = stringResource(R.string.qd_settings_widget_background),
                    supportingText = stringResource(R.string.qd_settings_widget_background_help),
                    selectedKey = appearanceStyle,
                    options = widgetStyleOptions.map { it.first to stringResource(it.second) },
                    onSelect = { style ->
                        appearanceStyle = style
                        when (style) {
                            "light" -> appearanceColor = 0xFFFFFFFFL
                            "dark" -> appearanceColor = 0xFF202124L
                        }
                        commitAppearance()
                    },
                )
                AnimatedSettingsVisibility(visible = appearanceStyle == "custom") {
                    SettingsDivider()
                    val red = ((appearanceColor shr 16) and 0xFF).toInt()
                    SliderSettingLabel(stringResource(R.string.qd_settings_red, red))
                    ResettableSlider(
                        modifier = Modifier.padding(horizontal = SettingsContentInset),
                        value = red / 255f,
                        onValueChange = { value ->
                            appearanceColor = SettingsSliderDefaults.withRed(
                                appearanceColor,
                                (value * 255).roundToInt(),
                            )
                        },
                        onValueChangeFinished = ::commitAppearance,
                        onReset = {
                            appearanceColor = SettingsSliderDefaults.resetRed(appearanceColor)
                            commitAppearance()
                        },
                        stateDescription = stringResource(R.string.qd_settings_red, red),
                    )
                    val green = ((appearanceColor shr 8) and 0xFF).toInt()
                    SliderSettingLabel(stringResource(R.string.qd_settings_green, green))
                    ResettableSlider(
                        modifier = Modifier.padding(horizontal = SettingsContentInset),
                        value = green / 255f,
                        onValueChange = { value ->
                            appearanceColor = SettingsSliderDefaults.withGreen(
                                appearanceColor,
                                (value * 255).roundToInt(),
                            )
                        },
                        onValueChangeFinished = ::commitAppearance,
                        onReset = {
                            appearanceColor = SettingsSliderDefaults.resetGreen(appearanceColor)
                            commitAppearance()
                        },
                        stateDescription = stringResource(R.string.qd_settings_green, green),
                    )
                    val blue = (appearanceColor and 0xFF).toInt()
                    SliderSettingLabel(stringResource(R.string.qd_settings_blue, blue))
                    ResettableSlider(
                        modifier = Modifier.padding(horizontal = SettingsContentInset),
                        value = blue / 255f,
                        onValueChange = { value ->
                            appearanceColor = SettingsSliderDefaults.withBlue(
                                appearanceColor,
                                (value * 255).roundToInt(),
                            )
                        },
                        onValueChangeFinished = ::commitAppearance,
                        onReset = {
                            appearanceColor = SettingsSliderDefaults.resetBlue(appearanceColor)
                            commitAppearance()
                        },
                        stateDescription = stringResource(R.string.qd_settings_blue, blue),
                    )
                }
                SettingsDivider()
                SliderSettingLabel(stringResource(R.string.qd_settings_widget_opacity, appearanceOpacity))
                ResettableSlider(
                    modifier = Modifier.padding(horizontal = SettingsContentInset),
                    value = appearanceOpacity / 100f,
                    onValueChange = { appearanceOpacity = (it * 100).roundToInt().coerceIn(0, 100) },
                    onValueChangeFinished = ::commitAppearance,
                    onReset = {
                        appearanceOpacity = WidgetAppearance.DEFAULT_OPACITY_PERCENT
                        commitAppearance()
                    },
                    startLabel = stringResource(R.string.qd_settings_more_transparent),
                    endLabel = stringResource(R.string.qd_settings_darker),
                    stateDescription = stringResource(R.string.qd_settings_widget_opacity, appearanceOpacity),
                )
                SettingsDivider()
                QuickEntryIconSetting(
                    widgetImageUri = widgetImageUri,
                    previewBitmap = previewBitmap,
                    onPickImage = onPickImage,
                    onResetImage = onResetImage,
                )
            }
        }
        }

        if (!appearanceOnly) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
               Text(stringResource(R.string.qd_settings_widgets), style = MaterialTheme.typography.titleSmall)

                Button(
                    onClick = {
                        try {
                            val mgr = android.appwidget.AppWidgetManager.getInstance(context)
                            val comp = android.content.ComponentName(context, QuickDailyReadWidget::class.java)
                            if (mgr.isRequestPinAppWidgetSupported) {
                                val cb = android.app.PendingIntent.getBroadcast(context, 1,
                                    Intent(context, ShortcutPinResultReceiver::class.java).setAction(ShortcutPinResultReceiver.ACTION_PIN_SUCCEEDED),
                                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE)
                                mgr.requestPinAppWidget(comp, null, cb)
                            } else {
                                context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
                            }
                        } catch (_: Exception) {
                            context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(painterResource(WidgetIconCatalog.note), null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.qd_read_widget_label))
                }

                Button(
                    onClick = { ShortcutHelper.pinShortcutToDesktop(context) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(WidgetIconCatalog.quickEntry),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.qd_settings_quick_capture_icon))
                }

                Button(
                    onClick = {
                        try {
                            val mgr = android.appwidget.AppWidgetManager.getInstance(context)
                            val comp = android.content.ComponentName(context, QuickNoteWidget::class.java)
                            if (mgr.isRequestPinAppWidgetSupported) {
                                val cb = android.app.PendingIntent.getBroadcast(context, 2,
                                    Intent(context, ShortcutPinResultReceiver::class.java).setAction(ShortcutPinResultReceiver.ACTION_PIN_SUCCEEDED),
                                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE)
                                mgr.requestPinAppWidget(comp, null, cb)
                            } else {
                                context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
                            }
                        } catch (_: Exception) {
                            context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(painterResource(WidgetIconCatalog.quickEntry), null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.qd_quicknote_widget_label))
                }

                Button(
                    onClick = {
                        try {
                            val mgr = android.appwidget.AppWidgetManager.getInstance(context)
                            val comp = android.content.ComponentName(context, TaskWidget::class.java)
                            if (mgr.isRequestPinAppWidgetSupported) {
                                val cb = android.app.PendingIntent.getBroadcast(context, 3,
                                    Intent(context, ShortcutPinResultReceiver::class.java).setAction(ShortcutPinResultReceiver.ACTION_PIN_SUCCEEDED),
                                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE)
                                mgr.requestPinAppWidget(comp, null, cb)
                            } else {
                                context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
                            }
                        } catch (_: Exception) {
                            context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(painterResource(WidgetIconCatalog.task), null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.qd_task_widget_label))
                }
            }
        }

        Text(stringResource(R.string.qd_settings_task_widget), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val taskPeriodOptions = listOf(
                    "today" to stringResource(R.string.qd_widget_scope_today),
                    "week" to stringResource(R.string.qd_widget_scope_week),
                    "month" to stringResource(R.string.qd_widget_scope_month),
                )
                CompactDropdownSetting(
                    label = stringResource(R.string.qd_settings_task_period),
                    supportingText = stringResource(R.string.qd_settings_task_period_help),
                    selectedKey = config.taskPeriod,
                    options = taskPeriodOptions,
                    onSelect = { key -> onConfigChange { copy(taskPeriod = key) } },
                )

                SettingsDivider()
                CompactDropdownSetting(
                    label = stringResource(R.string.qd_settings_completion_sound),
                    supportingText = stringResource(R.string.qd_settings_task_sound_help),
                    selectedKey = config.taskCompletionSoundMode,
                    options = TaskCompletionSoundMode.entries.map { it.key to stringResource(it.labelRes) },
                    onSelect = { key ->
                        val mode = TaskCompletionSoundMode.fromKey(key)
                        onConfigChange { copy(taskCompletionSoundMode = mode.key) }
                        TaskCompletionSoundPolicy.preview(context, mode)
                    },
                )
                SettingsDivider()
                CompletionTimestampSetting(
                    enabled = config.taskCompletionTimestamp,
                    format = config.taskCompletionTimestampFormat,
                    onEnabledChange = { enabled ->
                        onConfigChange { copy(taskCompletionTimestamp = enabled) }
                    },
                    onFormatChange = { format ->
                        onConfigChange { copy(taskCompletionTimestampFormat = format) }
                    },
                )
                SettingsDivider()
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = { Text(stringResource(R.string.qd_settings_group_by_date)) },
                    supportingContent = {
                        Text(
                            if (config.taskGroupByDate) {
                                stringResource(R.string.qd_settings_group_by_date_enabled)
                            } else {
                                stringResource(R.string.qd_settings_group_by_date_disabled)
                            },
                        )
                    },
                    trailingContent = {
                        Switch(
                            checked = config.taskGroupByDate,
                            onCheckedChange = { onConfigChange { copy(taskGroupByDate = it) } },
                        )
                    },
                )
                SettingsDivider()
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = { Text(stringResource(R.string.qd_settings_show_completed)) },
                    supportingContent = {
                        Text(
                            if (config.taskShowCompleted) {
                                stringResource(R.string.qd_settings_show_completed_enabled)
                            } else {
                                stringResource(R.string.qd_settings_show_completed_disabled)
                            },
                        )
                    },
                    trailingContent = {
                        Switch(
                            checked = config.taskShowCompleted,
                            onCheckedChange = {
                                onConfigChange { copy(taskShowCompleted = it) }
                            }
                        )
                    }
                )
                SettingsDivider()
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = { Text(stringResource(R.string.qd_settings_show_full_content)) },
                    supportingContent = {
                        Text(
                            if (config.taskShowFullContent) {
                                stringResource(R.string.qd_settings_show_full_content_enabled)
                            } else {
                                stringResource(R.string.qd_settings_show_full_content_disabled)
                            },
                        )
                    },
                    trailingContent = {
                        Switch(
                            checked = config.taskShowFullContent,
                            onCheckedChange = {
                                onConfigChange { copy(taskShowFullContent = it) }
                            }
                        )
                    }
                )
            }
        }
        }

       if (!embedded) {
        Spacer(Modifier.height(8.dp))
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Check, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.qd_settings_save_return))
        }
       }
    }
}

@Composable
private fun QuickEntryIconSetting(
    widgetImageUri: String,
    previewBitmap: Bitmap?,
    onPickImage: () -> Unit,
    onResetImage: () -> Unit,
) {
    Text(stringResource(R.string.qd_settings_quick_icon_title), style = MaterialTheme.typography.titleSmall)
    Text(
        stringResource(R.string.qd_settings_quick_icon_help),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
    )
    Spacer(Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(88.dp),
            shape = MaterialTheme.shapes.small,
            tonalElevation = 2.dp,
        ) {
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.qd_settings_current_icon),
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.ic_add_white),
                    contentDescription = stringResource(R.string.qd_settings_default_quick_icon),
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onPickImage,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(if (widgetImageUri.isNotEmpty()) R.string.qd_settings_change_image else R.string.qd_settings_choose_image))
            }
            OutlinedButton(
                onClick = onResetImage,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.qd_settings_reset_image))
            }
        }
    }

}

// ══════════════════════════════════════════════════════════
// Tab 4: Other (Updates, Accessibility, About)
// ══════════════════════════════════════════════════════════

@Composable
private fun StructuredAppearanceTab(
    context: android.content.Context,
    configState: State<DiaryConfig>,
    widgetImageUri: String,
    onConfigChange: OnConfigChange,
    onPickImage: () -> Unit,
    onResetImage: () -> Unit,
    onSave: () -> Unit,
    isActive: Boolean,
) {
    val config by configState
    var floatingOpacity by remember(config.floatingOpacity) { mutableIntStateOf(config.floatingOpacity) }
    var floatingNightModeKey by rememberSaveable {
        mutableStateOf(FloatingNoteAppearance.nightMode(context).key)
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CollapsibleSettingsSection(stringResource(R.string.qd_settings_editor_appearance)) {
                AppearanceSettingsSection(context = context, showHeading = false)
            }

            CollapsibleSettingsSection(stringResource(R.string.qd_settings_overlay_appearance)) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        CompactDropdownSetting(
                            label = stringResource(R.string.qd_settings_night_mode),
                            supportingText = stringResource(R.string.qd_settings_overlay_night_mode_help),
                            selectedKey = floatingNightModeKey,
                            options = listOf(
                                QuickDailyNightMode.DARK,
                                QuickDailyNightMode.LIGHT,
                                QuickDailyNightMode.SYSTEM,
                            ).map { it.key to stringResource(it.labelRes) },
                            onSelect = { key ->
                                floatingNightModeKey = key
                                FloatingNoteAppearance.setNightMode(
                                    context,
                                    QuickDailyNightMode.fromKey(key),
                                )
                            },
                        )
                        SettingsDivider()
                        Spacer(Modifier.height(12.dp))
                        SliderSettingLabel(stringResource(R.string.qd_settings_overlay_opacity, floatingOpacity))
                        ResettableSlider(
                            modifier = Modifier.padding(horizontal = SettingsContentInset),
                            value = floatingOpacity / 100f,
                            onValueChange = { floatingOpacity = (it * 100).roundToInt().coerceIn(0, 100) },
                            onValueChangeFinished = {
                                onConfigChange { copy(floatingOpacity = floatingOpacity) }
                                FloatingNoteAppearance.refresh(context)
                            },
                            onReset = {
                                floatingOpacity = FloatingNoteAppearance.DEFAULT_OPACITY_PERCENT
                                onConfigChange { copy(floatingOpacity = floatingOpacity) }
                                FloatingNoteAppearance.refresh(context)
                            },
                            startLabel = stringResource(R.string.qd_settings_more_transparent),
                            endLabel = stringResource(R.string.qd_settings_darker),
                            stateDescription = stringResource(R.string.qd_settings_opacity, floatingOpacity),
                        )
                    }
                }
            }

            CollapsibleSettingsSection(stringResource(R.string.qd_settings_widget_appearance)) {
                WidgetsTab(
                    widgetImageUri = widgetImageUri,
                    configState = configState,
                    onConfigChange = onConfigChange,
                    context = context,
                    onPickImage = onPickImage,
                    onResetImage = onResetImage,
                    onSave = {},
                    isActive = isActive,
                    appearanceOnly = true,
                    embedded = true,
                    showHeading = false,
                )
            }
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.qd_settings_save_return))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OtherTab(
    vaultPath: String,
    vaultDisplayPath: String,
    syncState: State<com.quickdaily.ObsidianSyncState>,
    obsidianVaultId: String,
    obsidianConfigUri: String,
    useCustomObsidianConfigPath: Boolean,
    obsidianConfigFolder: String,
    diaryFolder: String,
    dateFormat: String,
    templatePath: String,
    imageStoragePath: String,
    todayPathState: State<String>,
    obsidianDetected: Boolean,
    obsidianMsg: String,
    onVaultPathChange: (String) -> Unit,
    onObsidianConfigFolderChange: (String) -> Unit,
    onObsidianVaultIdChange: (String) -> Unit,
    onDiaryFolderChange: (String) -> Unit,
    onDateFormatChange: (String) -> Unit,
    onTemplatePathChange: (String) -> Unit,
    onImageStoragePathChange: (String) -> Unit,
    onCustomObsidianConfigPathChange: (Boolean) -> Unit,
    onPickVault: () -> Unit,
    onPickObsidianConfig: () -> Unit,
    onPickObsidianFolder: () -> Unit,
    onClearObsidianConfig: () -> Unit,
    onPickTemplate: () -> Unit,
    onPickImageStorage: () -> Unit,
    onPickDiaryFolder: () -> Unit,
    onReadObsidianConfig: () -> Unit,
    onSavePaths: () -> Unit,
    vaultEnabled: Boolean,
    onRestartOnboarding: () -> Unit,
    configState: State<DiaryConfig>,
    isCheckingUpdate: Boolean,
    updateInfo: com.quickdaily.util.ReleaseInfo?,
    updateStatus: String,
    updateErrors: List<com.quickdaily.util.SourceError>,
    isLatest: Boolean,
    context: android.content.Context,
    onConfigChange: OnConfigChange,
    onCheckUpdate: () -> Unit,
    onPickSafVault: () -> Unit = onPickVault,
) {
    val config by configState
    val otherScrollState = rememberScrollState()
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
            .verticalScroll(otherScrollState).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CollapsibleSettingsSection(
            title = stringResource(R.string.qd_settings_path_config),
            initiallyExpanded = false,
            summary = vaultDisplayPath.ifBlank { stringResource(R.string.qd_settings_vault_not_set) },
        ) {
            DiaryStorageTab(
                syncState = syncState,
                vaultPath = vaultPath,
                vaultDisplayPath = vaultDisplayPath,
                obsidianVaultId = obsidianVaultId,
                obsidianConfigUri = obsidianConfigUri,
                useCustomObsidianConfigPath = useCustomObsidianConfigPath,
                obsidianConfigFolder = obsidianConfigFolder,
                diaryFolder = diaryFolder,
                dateFormat = dateFormat,
                templatePath = templatePath,
                imageStoragePath = imageStoragePath,
                todayPathState = todayPathState,
                obsidianDetected = obsidianDetected,
                obsidianMsg = obsidianMsg,
                onVaultPathChange = onVaultPathChange,
                onObsidianConfigFolderChange = onObsidianConfigFolderChange,
                onObsidianVaultIdChange = onObsidianVaultIdChange,
                onDiaryFolderChange = onDiaryFolderChange,
                onDateFormatChange = onDateFormatChange,
                onTemplatePathChange = onTemplatePathChange,
                onImageStoragePathChange = onImageStoragePathChange,
                configState = configState,
                onConfigChange = onConfigChange,
                onCustomObsidianConfigPathChange = onCustomObsidianConfigPathChange,
                onReadObsidianConfig = onReadObsidianConfig,
                onPickObsidianConfig = onPickObsidianConfig,
                onPickObsidianFolder = onPickObsidianFolder,
                onClearObsidianConfig = onClearObsidianConfig,
                onPickVault = onPickVault,
                onPickSafVault = onPickSafVault,
                onPickTemplate = onPickTemplate,
                onPickImageStorage = onPickImageStorage,
                onPickDiaryFolder = onPickDiaryFolder,
                onSave = onSavePaths,
                vaultEnabled = vaultEnabled,
                embedded = true,
            )
        }

        CollapsibleSettingsSection(
            title = stringResource(R.string.qd_settings_permissions),
            initiallyExpanded = false,
        ) {
            PermissionRequestSection(context, showHeading = false)
        }

        CollapsibleSettingsSection(
            title = stringResource(R.string.qd_settings_feedback),
            initiallyExpanded = false,
        ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ListItem(colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = { Text(stringResource(R.string.qd_settings_logging)) },
                    supportingContent = {
                        Text(
                            settingSwitchDescription(
                                enabled = config.loggingEnabled,
                                enabledText = stringResource(R.string.qd_settings_logging_enabled),
                                disabledText = stringResource(R.string.qd_settings_logging_disabled),
                            ) + stringResource(R.string.qd_settings_logging_reminder),
                        )
                    },
                    trailingContent = {
                        Switch(checked = config.loggingEnabled, onCheckedChange = {
                            onConfigChange { copy(loggingEnabled = it) }
                            com.quickdaily.BetaLogger.configure(context, it, true)
                        })
                    }
                )
                SettingsDivider()
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onRestartOnboarding,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.qd_settings_reset_onboarding))
                }
            }
        }

        AnimatedSettingsVisibility(visible = config.loggingEnabled) {
            Text(
                stringResource(R.string.qd_settings_debug_log_warning),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
            Button(onClick = { com.quickdaily.BetaLogger.shareLog(context) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.BugReport, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.qd_settings_share_beta_log))
            }
        }
        }

        CollapsibleSettingsSection(
            title = stringResource(R.string.qd_settings_about),
            initiallyExpanded = true,
        ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pop-up Journal ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "A modified version of QuickDaily by IvanTszan (agarcabin), used under the MIT License. " +
                        "Copyright (c) 2026 IvanTszan (agarcabin).",
                    style = MaterialTheme.typography.bodySmall,
                )
                TextButton(onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/agarcabin/QuickDaily")))
                    }.onFailure { BetaLogger.logException("Settings/About", "open_github_failed", it) }
                }) { Text("Original project and license") }
            }
        }
        }
        Spacer(Modifier.height(24.dp))
    }
    }
}


@Composable
private fun AppearanceSettingsSection(
    context: android.content.Context,
    showHeading: Boolean = true,
) {
    val monetSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    var useMonet by rememberSaveable {
        mutableStateOf(QuickDailyThemePreferences.isMonetEnabled(context))
    }
    var selectedPresetKey by rememberSaveable {
        mutableStateOf(QuickDailyThemePreferences.selectedPreset(context).key)
    }
    var nightModeKey by rememberSaveable {
        mutableStateOf(QuickDailyThemePreferences.nightMode(context).key)
    }
    var darkBackgroundBrightness by rememberSaveable {
        mutableIntStateOf(QuickDailyThemePreferences.darkBackgroundBrightness(context))
    }
    val selectedPreset = QuickDailyAccentPreset.fromKey(selectedPresetKey)
    val selectedNightMode = QuickDailyNightMode.fromKey(nightModeKey)

    if (showHeading) {
        Text(
            stringResource(R.string.qd_settings_editor_appearance),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = SettingsContentInset, vertical = 4.dp),
        ) {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(stringResource(R.string.qd_settings_monet_color)) },
                supportingContent = {
                    Text(
                        when {
                            !monetSupported -> stringResource(R.string.qd_settings_monet_unsupported)
                            useMonet -> stringResource(R.string.qd_settings_monet_enabled)
                            else -> stringResource(R.string.qd_settings_monet_disabled)
                        },
                    )
                },
                trailingContent = {
                    Switch(
                        checked = useMonet && monetSupported,
                        enabled = monetSupported,
                        onCheckedChange = {
                            useMonet = it
                            QuickDailyThemePreferences.setMonetEnabled(context, it)
                        },
                    )
                },
            )
            AnimatedSettingsVisibility(visible = !(useMonet && monetSupported)) {
                SettingsDivider()
                Column(modifier = Modifier.padding(horizontal = SettingsContentInset, vertical = 12.dp)) {
                    Text(stringResource(R.string.qd_settings_preset_accent), style = MaterialTheme.typography.titleSmall)
                    Text(
                        stringResource(R.string.qd_settings_preset_accent_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                    ) {
                        items(QuickDailyAccentPreset.entries, key = { it.key }) { preset ->
                            FilterChip(
                                selected = !useMonet && selectedPreset == preset,
                                onClick = {
                                    selectedPresetKey = preset.key
                                    useMonet = false
                                    QuickDailyThemePreferences.selectAccentPreset(context, preset)
                                },
                                label = { Text(stringResource(preset.labelRes)) },
                                leadingIcon = {
                                    androidx.compose.foundation.layout.Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(preset.previewColor),
                                    )
                                },
                            )
                        }
                    }
                }
            }
            SettingsDivider()
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                CompactDropdownSetting(
                    label = stringResource(R.string.qd_settings_night_mode),
                    supportingText = stringResource(R.string.qd_settings_editor_night_mode_help),
                    selectedKey = nightModeKey,
                    options = listOf(
                        QuickDailyNightMode.DARK,
                        QuickDailyNightMode.LIGHT,
                        QuickDailyNightMode.SYSTEM,
                    ).map { it.key to stringResource(it.labelRes) },
                    onSelect = { key ->
                        nightModeKey = key
                        QuickDailyThemePreferences.setNightMode(context, QuickDailyNightMode.fromKey(key))
                    },
                )
                AnimatedSettingsVisibility(visible = shouldShowDarkBackgroundBrightness(selectedNightMode)) {
                    SettingsDivider()
                    Column {
                        Spacer(Modifier.height(12.dp))
                        SliderSettingLabel(stringResource(R.string.qd_settings_night_brightness, darkBackgroundBrightness))
                        ResettableSlider(
                            modifier = Modifier.padding(horizontal = SettingsContentInset),
                            value = darkBackgroundBrightness / 100f,
                            onValueChange = {
                                darkBackgroundBrightness = (it * 100f).roundToInt().coerceIn(0, 100)
                            },
                            onValueChangeFinished = {
                                QuickDailyThemePreferences.setDarkBackgroundBrightness(
                                    context,
                                    darkBackgroundBrightness,
                                )
                            },
                            onReset = {
                                darkBackgroundBrightness = QuickDailyThemePreferences.DEFAULT_DARK_BACKGROUND_BRIGHTNESS
                                QuickDailyThemePreferences.setDarkBackgroundBrightness(
                                    context,
                                    darkBackgroundBrightness,
                                )
                            },
                            valueRange = 0f..1f,
                            startLabel = stringResource(R.string.qd_settings_darker),
                            endLabel = stringResource(R.string.qd_settings_brighter),
                            stateDescription = stringResource(R.string.qd_settings_night_brightness, darkBackgroundBrightness),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRequestSection(
    context: android.content.Context,
    showHeading: Boolean = true,
) {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var refreshKey by remember { mutableIntStateOf(0) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        refreshKey++
    }
    val specs = remember {
        com.quickdaily.PermissionPolicy.visibleInSettings()
            .filter(com.quickdaily.PermissionPolicy::isApplicable)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun request(spec: com.quickdaily.PermissionSpec) {
        when (spec.kind) {
            com.quickdaily.PermissionKind.RUNTIME -> {
                spec.androidPermission?.let(permissionLauncher::launch)
            }
            com.quickdaily.PermissionKind.OVERLAY -> {
                try {
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                    )
                } catch (_: Exception) { }
            }
            com.quickdaily.PermissionKind.MANAGE_FILES -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    try {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                        )
                    } catch (_: Exception) { }
                }
            }
            com.quickdaily.PermissionKind.ACCESSIBILITY -> {
                try {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } catch (_: Exception) { }
            }
            com.quickdaily.PermissionKind.SYSTEM -> Unit
        }
    }

    if (showHeading) {
        Text(stringResource(R.string.qd_settings_permission_heading), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    }
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = SettingsContentInset, vertical = 8.dp),
        ) {
            Text(
                stringResource(R.string.qd_settings_permission_intro),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            specs.forEachIndexed { index, spec ->
                if (index > 0) {
                    SettingsDivider()
                }
                val status = remember(spec.id, refreshKey) {
                    com.quickdaily.PermissionPolicy.status(context, spec)
                }
                val (statusText, statusColor) = when (status) {
                    com.quickdaily.PermissionStatus.GRANTED -> stringResource(R.string.qd_settings_permission_granted) to MaterialTheme.colorScheme.primary
                    com.quickdaily.PermissionStatus.NOT_GRANTED -> stringResource(R.string.qd_settings_permission_not_granted) to MaterialTheme.colorScheme.error
                    com.quickdaily.PermissionStatus.NOT_REQUIRED -> stringResource(R.string.qd_settings_permission_not_required) to MaterialTheme.colorScheme.onSurfaceVariant
                    com.quickdaily.PermissionStatus.SYSTEM_MANAGED -> stringResource(R.string.qd_settings_permission_system_managed) to MaterialTheme.colorScheme.onSurfaceVariant
                }
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = { Text(stringResource(spec.titleRes)) },
                    supportingContent = {
                        Column {
                            Text(stringResource(spec.descriptionRes))
                            Text(
                                statusText,
                                color = statusColor,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    },
                    trailingContent = {
                        TextButton(
                            enabled = status == com.quickdaily.PermissionStatus.NOT_GRANTED,
                            onClick = { request(spec) },
                        ) {
                            Text(if (status == com.quickdaily.PermissionStatus.NOT_GRANTED) stringResource(R.string.qd_settings_permission_request) else statusText)
                        }
                    },
                )
            }
        }
    }
}

// ══════════════════════════════════════════════════════════
// Shared: ExposedDropdownMenu setting
// ══════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownSetting(
    label: String,
    supportingText: String? = null,
    selectedKey: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedKey }?.second ?: selectedKey
    val resolvedSupportingText = supportingText?.takeIf { it.isNotBlank() }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            supportingText = resolvedSupportingText?.let { text -> { Text(text) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (key, display) ->
                SettingsDropdownMenuItem(
                    label = display,
                    selected = key == selectedKey,
                    onClick = { onSelect(key); expanded = false },
                )
            }
        }
    }
}

