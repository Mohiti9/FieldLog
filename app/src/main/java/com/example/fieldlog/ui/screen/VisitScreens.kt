package com.example.fieldlog.ui.screen

import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fieldlog.domain.model.SyncStatus
import com.example.fieldlog.domain.model.SyncWorkState
import com.example.fieldlog.domain.model.Visit
import com.example.fieldlog.domain.model.VisitOutcome
import com.example.fieldlog.ui.theme.LocalVisitSyncDimensions
import com.example.fieldlog.ui.theme.VisitSyncTokens
import com.example.fieldlog.ui.viewmodel.VisitsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitSyncApp(viewModel: VisitsViewModel) {
    var showAddVisit by rememberSaveable { mutableStateOf(false) }
    var selectedVisit by remember { mutableStateOf<Visit?>(null) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val dimensions = LocalVisitSyncDimensions.current
    val configuration = LocalConfiguration.current
    val sheetMaxHeight = configuration.screenHeightDp.dp * if (dimensions.compact) 0.94f else 0.86f

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddVisit = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add visit")
            }
        }
    ) { insets ->
        TodayScreen(
            visits = state.visits,
            networkConnected = state.isNetworkConnected,
            syncWorkState = state.syncWorkState,
            showAllVisits = state.showAllVisits,
            onShowAllVisits = viewModel::showAllVisits,
            onRetry = viewModel::retrySync,
            onVisitClick = { selectedVisit = it },
            loading = state.isLoading,
            modifier = Modifier.padding(insets)
        )
    }

    if (showAddVisit) {
        ModalBottomSheet(
            onDismissRequest = { showAddVisit = false },
            shape = RoundedCornerShape(
                topStart = dimensions.cardCorner,
                topEnd = dimensions.cardCorner
            ),
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            VisitForm(
                saving = state.isSaving,
                error = state.errorMessage,
                dismissError = viewModel::dismissError,
                onBack = { showAddVisit = false },
                onSave = { name, outcome, note, photoUri, capturePath ->
                    viewModel.save(name, outcome, note, photoUri) {
                        capturePath?.let { File(it).delete() }
                        showAddVisit = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = sheetMaxHeight)
            )
        }
    }

    selectedVisit?.let { visit ->
        ModalBottomSheet(
            onDismissRequest = { selectedVisit = null },
            shape = RoundedCornerShape(
                topStart = VisitSyncTokens.Space30,
                topEnd = VisitSyncTokens.Space30
            ),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            VisitDetailsSheet(visit)
        }
    }
}

private enum class VisitFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    FAILED("Failed"),
    SYNCED("Synced")
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun TodayScreen(
    visits: List<Visit>,
    networkConnected: Boolean,
    syncWorkState: SyncWorkState,
    showAllVisits: Boolean,
    onShowAllVisits: (Boolean) -> Unit,
    onRetry: () -> Unit,
    onVisitClick: (Visit) -> Unit,
    loading: Boolean,
    modifier: Modifier = Modifier
) {
    val dimensions = LocalVisitSyncDimensions.current
    val shortHeight = LocalConfiguration.current.screenHeightDp <= 560
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(VisitFilter.ALL) }

    val visibleVisits = remember(visits, search, filter) {
        visits.filter { visit ->
            val matchesSearch = search.isBlank() ||
                visit.shopName.contains(search, true) ||
                visit.note.contains(search, true)

            val matchesFilter = when (filter) {
                VisitFilter.ALL -> true
                VisitFilter.PENDING -> visit.syncStatus == SyncStatus.PENDING || visit.syncStatus == SyncStatus.SYNCING
                VisitFilter.FAILED -> visit.syncStatus == SyncStatus.FAILED
                VisitFilter.SYNCED -> visit.syncStatus == SyncStatus.SYNCED
            }
            matchesSearch && matchesFilter
        }
    }

    val syncActive = syncWorkState != SyncWorkState.IDLE ||
        visits.any { it.syncStatus == SyncStatus.SYNCING }

    Column(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensions.pageHorizontal,
                    vertical = dimensions.pageVertical
                )
                .widthIn(max = dimensions.contentMaxWidth)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(
                if (shortHeight) VisitSyncTokens.SpaceXSmall else dimensions.sectionGap
            )
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "VISITS • FIELDSYNC",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Good ${greeting()},",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Your route, all in one place",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    NetworkStatusPill(connected = networkConnected)
                }
            }

            NetworkStatusBanner(connected = networkConnected, dense = shortHeight)

            if (!shortHeight) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensions.cardCorner),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        Modifier.padding(dimensions.cardPadding),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = if (showAllVisits) "YOUR VISIT HISTORY" else "TODAY’S ROUTE",
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.76f),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(VisitSyncTokens.Space6))
                            Text(
                                text = "${visits.size} ${if (visits.size == 1) "visit" else "visits"}",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = when {
                                    syncWorkState == SyncWorkState.RUNNING || visits.any { it.syncStatus == SyncStatus.SYNCING } -> "Syncing saved visits in the background"
                                    syncWorkState == SyncWorkState.QUEUED && !networkConnected -> "Waiting for an internet connection"
                                    syncWorkState == SyncWorkState.QUEUED -> "Sync is queued for its next attempt"
                                    visits.any { it.syncStatus != SyncStatus.SYNCED } -> "Saved on this device · sync will resume when connected"
                                    else -> "Every visit is up to date"
                                },
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.84f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(VisitSyncTokens.IconLarge)
                        )
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Visits",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = !showAllVisits,
                        onClick = { onShowAllVisits(false) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("Today")
                    }
                    SegmentedButton(
                        selected = showAllVisits,
                        onClick = { onShowAllVisits(true) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("All")
                    }
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search shops or notes") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(dimensions.cardCorner)
            )

            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(VisitSyncTokens.SpaceSmall)
            ) {
                VisitFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text(option.label) }
                    )
                }
            }

            if (syncActive) {
                Row(
                    Modifier
                        .align(Alignment.End)
                        .padding(horizontal = VisitSyncTokens.SpaceMedium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VisitSyncTokens.SpaceSmall)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(VisitSyncTokens.IconMedium),
                        strokeWidth = VisitSyncTokens.StrokeMedium
                    )
                    Text(
                        text = when {
                            syncWorkState == SyncWorkState.QUEUED && !networkConnected -> "Waiting for connection"
                            syncWorkState == SyncWorkState.QUEUED -> "Sync queued…"
                            else -> "Syncing visits…"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (visits.any { it.syncStatus == SyncStatus.FAILED || it.syncStatus == SyncStatus.PENDING }) {
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Default.Refresh, null)
                    Spacer(Modifier.width(VisitSyncTokens.SpaceSmall))
                    Text("Retry sync")
                }
            }
        }

        if (loading) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (visibleVisits.isEmpty()) {
            EmptyState(
                Modifier.weight(1f),
                hasSearch = search.isNotBlank() || filter != VisitFilter.ALL
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(
                    minSize = if (dimensions.compact) VisitSyncTokens.VisitGridCompactMin else VisitSyncTokens.VisitGridExpandedMin
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = dimensions.contentMaxWidth)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(
                    horizontal = dimensions.pageHorizontal,
                    vertical = dimensions.pageVertical
                ),
                horizontalArrangement = Arrangement.spacedBy(dimensions.sectionGap),
                verticalArrangement = Arrangement.spacedBy(dimensions.sectionGap)
            ) {
                items(visibleVisits, key = { it.id }) { visit ->
                    VisitCard(
                        visit = visit,
                        onClick = { onVisitClick(visit) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkStatusBanner(connected: Boolean, dense: Boolean) {
    val (title, subtitle, color, icon) = if (connected) {
        Quad("Connected", "New visits sync in the background", MaterialTheme.colorScheme.primaryContainer, Icons.Default.CheckCircle)
    } else {
        Quad("No internet connection", "Visits are saved here and sync when you reconnect", MaterialTheme.colorScheme.errorContainer, Icons.Default.CloudOff)
    }

    Surface(
        shape = RoundedCornerShape(VisitSyncTokens.Space18),
        color = color
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = VisitSyncTokens.SpaceLarge,
                    vertical = if (dense) VisitSyncTokens.SpaceXSmall else VisitSyncTokens.SpaceMedium
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(VisitSyncTokens.Space20)
            )
            Spacer(Modifier.width(VisitSyncTokens.SpaceMedium))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!dense) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkStatusPill(connected: Boolean) {
    val color = if (connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val container = if (connected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer

    Surface(
        shape = CircleShape,
        color = container
    ) {
        Row(
            Modifier.padding(
                horizontal = VisitSyncTokens.SpaceMedium,
                vertical = VisitSyncTokens.SpaceSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VisitSyncTokens.SpaceXSmall)
        ) {
            Icon(
                imageVector = if (connected) Icons.Default.CheckCircle else Icons.Default.CloudOff,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(VisitSyncTokens.IconSmall)
            )
            Text(
                text = if (connected) "Online" else "Offline",
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
    }
}

private data class Quad<T>(
    val first: String,
    val second: String,
    val third: T,
    val fourth: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun VisitCard(visit: Visit, onClick: () -> Unit) {
    val dimensions = LocalVisitSyncDimensions.current
    val statusColor = when (visit.syncStatus) {
        SyncStatus.SYNCED -> MaterialTheme.colorScheme.primary
        SyncStatus.FAILED -> MaterialTheme.colorScheme.error
        SyncStatus.SYNCING -> MaterialTheme.colorScheme.tertiary
        SyncStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimensions.cardCorner),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = VisitSyncTokens.Hairline)
    ) {
        Column(
            Modifier.padding(dimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(VisitSyncTokens.Space10)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = visit.shopName,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = formatDate(visit.createdAt),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = visit.outcome.label,
                        modifier = Modifier.padding(
                            horizontal = VisitSyncTokens.Space11,
                            vertical = VisitSyncTokens.Space7
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            if (visit.note.isNotBlank()) {
                Text(
                    text = visit.note,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VisitSyncTokens.Space7)
            ) {
                Box(
                    Modifier
                        .size(VisitSyncTokens.SpaceSmall)
                        .background(statusColor, CircleShape)
                )
                Text(
                    text = statusLabel(visit.syncStatus),
                    color = statusColor,
                    style = MaterialTheme.typography.labelSmall
                )
                if (visit.photoPath != null) {
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Photo attached",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(VisitSyncTokens.Space18)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier, hasSearch: Boolean = false) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(VisitSyncTokens.SpaceXXLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Storefront,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(VisitSyncTokens.SpaceXXXLarge)
        )
        Spacer(Modifier.height(VisitSyncTokens.Space18))
        Text(
            text = if (hasSearch) "No visits match" else "A fresh day, a fresh route",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = if (hasSearch) "Try another search or filter." else "Log a shop visit to get started. It’ll be saved safely on this device.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun VisitForm(
    saving: Boolean,
    error: String?,
    dismissError: () -> Unit,
    onBack: () -> Unit,
    onSave: (String, VisitOutcome, String, String?, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = LocalVisitSyncDimensions.current
    var name by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var outcome by rememberSaveable { mutableStateOf(VisitOutcome.ORDER_PLACED) }
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var capturePath by rememberSaveable { mutableStateOf<String?>(null) }
    var cameraError by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            capturePath?.let { path -> File(path).delete() }
            photoUri = it.toString()
            capturePath = null
        }
    }

    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        if (captured) {
            photoUri = pendingCameraUri
            capturePath = pendingCameraPath
            cameraError = null
        } else {
            pendingCameraPath?.let { File(it).delete() }
            cameraError = "Camera capture was cancelled. You can try again or choose a gallery photo."
        }
    }

    Column(modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(dimensions.controlHeight)
                .widthIn(max = dimensions.contentMaxWidth)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = dimensions.pageHorizontal),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "Close add visit")
            }
            Column {
                Text(
                    text = "NEW VISIT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Log a shop visit",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = dimensions.contentMaxWidth)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensions.pageHorizontal),
            verticalArrangement = Arrangement.spacedBy(dimensions.sectionGap)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Shop name") },
                placeholder = { Text("e.g. Green Valley Market") },
                singleLine = true,
                shape = RoundedCornerShape(dimensions.cardCorner),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                isError = error != null && name.isBlank()
            )

            Column(verticalArrangement = Arrangement.spacedBy(VisitSyncTokens.SpaceSmall)) {
                Text(
                    text = "How did it go?",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleMedium
                )
                VisitOutcome.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(VisitSyncTokens.SpaceSmall)) {
                        row.forEach { option ->
                            FilterChip(
                                selected = outcome == option,
                                onClick = { outcome = option },
                                label = { Text(option.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 500) note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Visit notes (optional)") },
                placeholder = { Text("Anything to remember for next time?") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(dimensions.cardCorner),
                supportingText = { Text("${note.length}/500") }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(VisitSyncTokens.SpaceSmall)) {
                OutlinedButton(
                    onClick = {
                        cameraError = null
                        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
                            cameraError = "No camera is available on this device. Choose a photo from your gallery."
                        } else {
                            runCatching {
                                capturePath?.let { File(it).delete() }
                                val directory = File(context.cacheDir, "camera-captures").apply { mkdirs() }
                                val file = File(directory, "${UUID.randomUUID()}.jpg")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                pendingCameraPath = file.absolutePath
                                pendingCameraUri = uri.toString()
                                camera.launch(uri)
                            }.onFailure {
                                cameraError = "Couldn’t open the camera. Choose a photo from your gallery instead."
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensions.controlHeight),
                    shape = RoundedCornerShape(dimensions.cardCorner)
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(VisitSyncTokens.SpaceSmall))
                    Text("Camera")
                }

                OutlinedButton(
                    onClick = {
                        cameraError = null
                        picker.launch(arrayOf("image/*"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensions.controlHeight),
                    shape = RoundedCornerShape(dimensions.cardCorner)
                ) {
                    Icon(Icons.Default.Collections, contentDescription = null)
                    Spacer(Modifier.width(VisitSyncTokens.SpaceSmall))
                    Text("Gallery")
                }
            }

            photoUri?.let { uri -> PickedPhotoPreview(Uri.parse(uri)) }

            Text(
                text = "We’ll save this visit to your device first. Sync happens in the background when internet is available.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            (cameraError ?: error)?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.errorContainer,
                            RoundedCornerShape(VisitSyncTokens.Space14)
                        )
                        .clickable {
                            cameraError = null
                            dismissError()
                        }
                        .padding(VisitSyncTokens.SpaceMedium)
                )
            }
        }

        Button(
            onClick = { onSave(name, outcome, note, photoUri, capturePath) },
            enabled = !saving,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = dimensions.contentMaxWidth)
                .align(Alignment.CenterHorizontally)
                .padding(
                    horizontal = dimensions.pageHorizontal,
                    vertical = VisitSyncTokens.Space14
                )
                .height(dimensions.controlHeight),
            shape = RoundedCornerShape(dimensions.cardCorner)
        ) {
            if (saving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(VisitSyncTokens.Space20),
                    strokeWidth = VisitSyncTokens.StrokeMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(VisitSyncTokens.Space10))
                Text("Saving visit…")
            } else {
                Text("Save visit", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PickedPhotoPreview(uri: Uri) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, 1200)
            }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            }
        }
    }
    bitmap?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = "Selected shop photo",
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = VisitSyncTokens.PhotoPreviewHeight),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun VisitDetailsSheet(visit: Visit) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = visit.photoPath) {
        value = withContext(Dispatchers.IO) {
            visit.photoPath?.let { path ->
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                BitmapFactory.decodeFile(path, BitmapFactory.Options().apply {
                    inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, 1400)
                })
            }
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = VisitSyncTokens.SpaceXLarge)
            .padding(bottom = VisitSyncTokens.Space34),
        verticalArrangement = Arrangement.spacedBy(VisitSyncTokens.Space14)
    ) {
        Text(
            text = "VISIT DETAILS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = visit.shopName,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = visit.outcome.label,
                modifier = Modifier.padding(
                    horizontal = VisitSyncTokens.SpaceMedium,
                    vertical = VisitSyncTokens.Space7
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.labelMedium
            )
        }
        Text(
            text = formatDate(visit.createdAt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(VisitSyncTokens.SpaceSmall)
                    .background(statusTint(visit.syncStatus), CircleShape)
            )
            Spacer(Modifier.width(VisitSyncTokens.SpaceSmall))
            Text(
                text = statusLabel(visit.syncStatus),
                style = MaterialTheme.typography.labelLarge
            )
        }
        if (visit.note.isNotBlank()) {
            Text(
                text = "Notes",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = visit.note,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Shop-front photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = VisitSyncTokens.PhotoSheetMaxHeight),
                contentScale = ContentScale.Crop
            )
        }
    }
}

private fun greeting(): String = when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
    in 5..11 -> "morning"
    in 12..16 -> "afternoon"
    else -> "evening"
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("EEE, h:mm a", Locale.getDefault()).format(Date(timestamp))

private fun sampleSize(width: Int, height: Int, target: Int): Int {
    var sample = 1
    while (maxOf(width, height) / (sample * 2) >= target) sample *= 2
    return sample
}

private fun statusLabel(status: SyncStatus): String = when (status) {
    SyncStatus.SYNCED -> "Synced"
    SyncStatus.SYNCING -> "Syncing…"
    SyncStatus.FAILED -> "Sync failed · retry available"
    SyncStatus.PENDING -> "Saved locally · pending sync"
}

@Composable
private fun statusTint(status: SyncStatus) = when (status) {
    SyncStatus.SYNCED -> MaterialTheme.colorScheme.primary
    SyncStatus.SYNCING -> MaterialTheme.colorScheme.tertiary
    SyncStatus.FAILED -> MaterialTheme.colorScheme.error
    SyncStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
}
