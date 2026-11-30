package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AnnouncementEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PasswordSecurity
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserEntity
import com.example.data.remote.VpsNetworkClient
import com.example.data.local.UserRole
import com.example.data.local.WaNumberStatus
import com.example.data.repository.GlobalSearchItem
import com.example.ui.components.BlobExpression
import com.example.ui.components.BlobMascotState
import com.example.ui.components.ChipTone
import com.example.ui.components.IxhAlertBanner
import com.example.ui.components.IxhBlobMascot
import com.example.ui.components.IxhBlobMascotSlot
import com.example.ui.components.IxhBlobSlotStyle
import com.example.ui.components.IxhCard
import com.example.ui.components.IxhCircleIcon
import com.example.ui.components.IxhEmptyStateCard
import com.example.ui.components.IxhNeubrutalToggle
import com.example.ui.components.IxhOrganicModuleBanner
import com.example.ui.components.IxhOrganicStatTile
import com.example.ui.components.IxhOrganicWaveDivider
import com.example.ui.components.IxhPasswordField
import com.example.ui.components.IxhPrimaryButton
import com.example.ui.components.IxhReminderReliabilityCard
import com.example.ui.components.IxhSculptedFab
import com.example.ui.components.rememberNotificationPermissionRequester
import com.example.ui.components.IxhSculptedFilterChip
import com.example.ui.components.IxhSculptedSectionHeader
import com.example.ui.components.IxhSecondaryButton
import com.example.ui.components.IxhSegmentedTabs
import com.example.ui.components.IxhStatusChip
import com.example.ui.components.IxhStyledTextField
import com.example.ui.components.IxhSubScreenTopBar
import com.example.ui.components.IxhSystemIconType
import com.example.ui.components.MainNavTab
import com.example.ui.components.formatBackupPathDisplay
import com.example.ui.components.formatIndonesianWaPhone
import com.example.ui.components.formatWaStatusLabel
import com.example.ui.components.ixhOrganicScreenBackdrop
import com.example.ui.components.neubrutalShadow
import com.example.ui.theme.IxhAdaptiveGlassLayer
import com.example.ui.theme.IxhAmberBg
import com.example.ui.theme.IxhBlue
import com.example.ui.theme.IxhBlueBg
import com.example.ui.theme.LocalIxhDesign
import com.example.ui.theme.IxhBlueText
import com.example.ui.theme.IxhCream
import com.example.ui.theme.IxhGreen
import com.example.ui.theme.IxhGreenBg
import com.example.ui.theme.IxhGreenText
import com.example.ui.theme.IxhInk
import com.example.ui.theme.IxhLiquidGlassSupport
import com.example.ui.theme.IxhPopCoral
import com.example.ui.theme.IxhPopLavender
import com.example.ui.theme.IxhPopMint
import com.example.ui.theme.IxhPopPink
import com.example.ui.theme.IxhPopSky
import com.example.ui.theme.IxhRed
import com.example.ui.theme.IxhRedBg
import com.example.ui.theme.IxhSurfaceMuted
import com.example.ui.theme.IxhTextSecondary
import com.example.ui.theme.IxhWhite
import com.example.ui.theme.IxhYellow
import com.example.ui.theme.IxhYellowLight
import com.example.ui.theme.VisualThemeStyle
import com.example.ui.theme.ixhCompatBackdropSource
import com.example.ui.theme.rememberIxhCompatBackdropState
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlin.math.roundToInt
import com.example.ui.viewmodel.AppScreenRoute
import com.example.ui.viewmodel.BackupUiState
import com.example.ui.viewmodel.BotConnectionState
import com.example.ui.viewmodel.SyncQueueUiState
import com.example.ui.viewmodel.TourUiState

// =========================================================================
// §22.3 GLOBAL SEARCH SCREEN (OFFLINE-READY + RBAC ENFORCED)
// =========================================================================

@Composable
fun GlobalSearchScreen(
    activeUser: UserEntity,
    query: String,
    selectedCategory: String,
    results: List<GlobalSearchItem>,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSelectResult: (GlobalSearchItem) -> Unit,
    onBack: () -> Unit
) {
    val design = LocalIxhDesign.current
    val categories = listOf("Semua", "Siswa", "Tugas", "Jadwal", "Kas", "Pengumuman", "Absensi")
    val isSiswa = activeUser.role == UserRole.SISWA.name
    val searchBoxShape = RoundedCornerShape(topStart = 18.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 20.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(
            title = "Pencarian Global IX-H",
            onBack = onBack,
            rightContent = {
                IxhStatusChip(
                    text = "Akses ${activeUser.role}",
                    tone = ChipTone.OUTLINE_YELLOW
                )
            }
        )

        IxhOrganicModuleBanner(
            eyebrowTag = "Pencarian Lintas Modul",
            title = "Cari Data Kelas IX-H",
            subtitle = "${results.size} hasil siap telusur dari database lokal Room.",
            iconType = IxhSystemIconType.BERANDA
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neubrutalShadow(enabled = !design.isGlass, cornerRadius = 15.dp, offsetY = 3.dp, offsetX = 2.2.dp, shadowColor = design.resolvedShadowColor)
                .clip(searchBoxShape)
                .background(design.resolvedSurface, searchBoxShape)
                .border(2.4.dp, design.resolvedOutline, searchBoxShape)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        "Cari siswa, jadwal, tugas, kas, pengumuman...",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Cari",
                        tint = design.resolvedInk
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Hapus Pencarian",
                            tint = design.resolvedInk,
                            modifier = Modifier
                                .clickable { onQueryChange("") }
                                .testTag("global_search_clear")
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input"),
                singleLine = true,
                shape = searchBoxShape,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = design.resolvedInk),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = design.resolvedInk
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory.equals(cat, ignoreCase = true)
                IxhSculptedFilterChip(
                    label = cat,
                    selected = isSelected,
                    onClick = { onCategoryChange(cat) },
                    modifier = Modifier.testTag("global_search_cat_$cat")
                )
            }
        }

        IxhAlertBanner(
            title = if (isSiswa) "Filter Privasi Role Siswa Aktif" else "Pencarian Lintas Modul (Offline-Ready)",
            text = if (isSiswa) {
                "Sebagai Siswa, hasil pencarian hanya menampilkan jadwal, tugas, pengumuman resmi, dan data kas/kehadiran milikmu sendiri."
            } else {
                "Menampilkan hasil pencarian instan dari database lokal Room (${results.size} item cocok)."
            },
            tone = if (isSiswa) ChipTone.BLUE else ChipTone.YELLOW
        )

        if (results.isEmpty()) {
            IxhEmptyStateCard(
                title = if (query.isBlank()) "Belum ada data pada kategori $selectedCategory." else "Hasil untuk \"$query\" tidak ditemukan.",
                subtitle = "Coba kata kunci lain atau pilih kategori 'Semua' untuk menelusuri data kelas IX-H.",
                mascotState = BlobMascotState.IDLE,
                testTag = "global_search_empty_state"
            )
        } else {
            results.forEach { item ->
                val (catTone, stripe) = when (item.category) {
                    "Tugas" -> ChipTone.RED to IxhRed
                    "Jadwal" -> ChipTone.BLUE to IxhBlue
                    "Kas" -> ChipTone.GREEN to IxhGreen
                    "Pengumuman" -> ChipTone.YELLOW to IxhYellow
                    "Absensi" -> ChipTone.OUTLINE_YELLOW to IxhYellow
                    else -> ChipTone.NEUTRAL to IxhInk
                }
                IxhCard(
                    backgroundColor = IxhWhite,
                    leftStripeColor = stripe,
                    onClick = { onSelectResult(item) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IxhStatusChip(text = item.category, tone = catTone)
                        IxhStatusChip(text = item.badgeText, tone = ChipTone.NEUTRAL)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = IxhInk
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = IxhTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}

// =========================================================================
// §22.1 BACKUP & RESTORE DATABASE SCREEN (ADMIN ONLY + SHA-256 CHECKSUM)
// =========================================================================

@Composable
fun BackupRestoreScreen(
    activeUser: UserEntity,
    backupState: BackupUiState,
    onCreateBackupNow: () -> Unit,
    onRestoreFromBackupJson: (String) -> Unit,
    onBack: () -> Unit
) {
    val isAdmin = activeUser.role == UserRole.ADMIN.name
    var jsonInput by remember(backupState.latestBackupJson) {
        mutableStateOf(backupState.latestBackupJson)
    }
    var showConfirmRestoreDialog by remember { mutableStateOf(false) }

    val backupDesign = LocalIxhDesign.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(
            title = "Backup & Restore Database",
            onBack = onBack,
            rightContent = {
                IxhStatusChip(text = "Schema v3", tone = ChipTone.OUTLINE_YELLOW)
            }
        )

        if (!isAdmin) {
            IxhCard(
                backgroundColor = IxhWhite,
                hasHardShadow = true,
                contentPadding = PaddingValues(22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IxhCircleIcon(
                        icon = Icons.Outlined.Lock,
                        bgColor = IxhRedBg,
                        iconTint = IxhRed,
                        size = 54.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Khusus Admin Sistem",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = backupDesign.resolvedInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Fitur pencadangan dan pemulihan database hanya dapat dijalankan oleh Admin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = backupDesign.resolvedTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            IxhOrganicModuleBanner(
                eyebrowTag = "Proteksi SHA-256",
                title = "Brankas Snapshot Data",
                subtitle = "Cadangkan atau pulihkan database lokal dengan validasi integritas.",
                iconType = IxhSystemIconType.KAS,
                trailingContent = {
                    IxhOrganicStatTile(
                        label = "Entitas",
                        value = "${backupState.lastBackupTotalRecords}",
                        accentColor = IxhGreenBg
                    )
                }
            )

            IxhAlertBanner(
                title = "Proteksi Integritas SHA-256 & Versi Schema",
                text = "Setiap paket backup memvalidasi checksum SHA-256 dan versi schema (v3) sebelum memulihkan tabel pengguna, kas, jadwal, tugas, pengumuman, dan pengaturan.",
                tone = ChipTone.YELLOW,
                icon = Icons.Outlined.VerifiedUser
            )

            if (backupState.statusMessage.isNotBlank()) {
                IxhAlertBanner(
                    title = if (backupState.isError) "Operasi Gagal" else "Status Backup & Restore",
                    text = backupState.statusMessage,
                    tone = if (backupState.isError) ChipTone.RED else ChipTone.GREEN
                )
            }

            IxhCard(
                backgroundColor = IxhYellowLight,
                borderColor = IxhInk,
                hasHardShadow = true,
                contentPadding = PaddingValues(15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IxhCircleIcon(
                            icon = Icons.Outlined.Backup,
                            bgColor = IxhYellow,
                            hasBorder = true,
                            size = 40.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Cadangkan Database Lokal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = backupDesign.resolvedInk
                            )
                            Text(
                                text = "Simpan snapshot JSON terverifikasi",
                                style = MaterialTheme.typography.bodySmall,
                                color = backupDesign.resolvedTextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IxhStatusChip(
                        text = "${backupState.lastBackupTotalRecords} entitas",
                        tone = ChipTone.GREEN
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(backupDesign.resolvedSurface)
                        .border(2.dp, backupDesign.resolvedOutline, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Waktu Backup Terakhir: ${backupState.lastBackupTime}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = backupDesign.resolvedInk
                    )
                    Text(
                        text = "Lokasi File: ${formatBackupPathDisplay(backupState.localFilePath)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = backupDesign.resolvedTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (backupState.lastBackupChecksum.isNotBlank()) {
                        Text(
                            text = "SHA-256: ${backupState.lastBackupChecksum.take(24)}...",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = backupDesign.resolvedSuccessText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                IxhPrimaryButton(
                    text = "Buat Backup Sekarang",
                    icon = Icons.Outlined.Backup,
                    onClick = onCreateBackupNow,
                    testTag = "create_backup_button"
                )
            }

            IxhOrganicWaveDivider()

            IxhCard(
                backgroundColor = IxhWhite,
                hasHardShadow = true,
                contentPadding = PaddingValues(15.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IxhCircleIcon(
                        icon = Icons.Outlined.Restore,
                        bgColor = IxhBlueBg,
                        iconTint = IxhBlue,
                        hasBorder = true,
                        size = 38.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Pulihkan Database (Restore)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = backupDesign.resolvedInk
                        )
                        Text(
                            text = "Verifikasi checksum & ganti data operasional dengan paket backup",
                            style = MaterialTheme.typography.bodySmall,
                            color = backupDesign.resolvedTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                if (jsonInput.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IxhStatusChip(
                            text = "JSON • ${jsonInput.length} karakter",
                            tone = ChipTone.BLUE
                        )
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Button) { jsonInput = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Bersihkan JSON",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = backupDesign.resolvedErrorText,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                IxhStyledTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = "Paket JSON Backup (Schema v3)",
                    placeholder = "Tempelkan isi file backup JSON atau buat backup di atas terlebih dahulu...",
                    singleLine = false,
                    minLines = 4,
                    maxLines = 8,
                    fontFamily = FontFamily.Monospace,
                    testTag = "backup_json_input"
                )

                Spacer(modifier = Modifier.height(12.dp))
                IxhSecondaryButton(
                    text = "Verifikasi & Pulihkan Database",
                    icon = Icons.Outlined.Restore,
                    onClick = { showConfirmRestoreDialog = true },
                    enabled = jsonInput.isNotBlank(),
                    testTag = "restore_backup_button"
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }

    if (showConfirmRestoreDialog) {
        val design = LocalIxhDesign.current
        AlertDialog(
            onDismissRequest = { showConfirmRestoreDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = design.resolvedSurface,
            title = {
                Text(
                    text = "Konfirmasi Pemulihan Database?",
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk
                )
            },
            text = {
                Text(
                    text = "Data operasional saat ini akan diganti dengan isi paket backup setelah verifikasi SHA-256 dan schemaVersion=3 berhasil. Riwayat operasi ini akan dicatat di Audit Log.",
                    color = design.resolvedInk
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmRestoreDialog = false
                        onRestoreFromBackupJson(jsonInput)
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_restore_button")
                ) {
                    Text("Ya, Pulihkan", color = design.resolvedErrorText, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmRestoreDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = design.resolvedInk)
                }
            }
        )
    }
}

// =========================================================================
// STORYBOARD 16: PENGUMUMAN KELAS (MAKS 2 DISEMATKAN, DRAF, PENTING/KEGIATAN/INFO)
// =========================================================================

@Composable
fun AnnouncementsListScreen(
    activeUser: UserEntity,
    announcements: List<AnnouncementEntity>,
    onOpenDetail: (AnnouncementEntity) -> Unit,
    onNavigateCreate: () -> Unit,
    onBack: () -> Unit
) {
    val isSiswa = activeUser.role == UserRole.SISWA.name
    var filterTab by remember { mutableIntStateOf(0) } // 0=Semua, 1=Penting, 2=Kegiatan, 3=Draf

    val visibleList = announcements.filter {
        if (isSiswa && it.isDraft) return@filter false
        when (filterTab) {
            1 -> it.category.equals("Penting", ignoreCase = true) && !it.isDraft
            2 -> it.category.equals("Kegiatan", ignoreCase = true) && !it.isDraft
            3 -> it.isDraft
            else -> !it.isDraft
        }
    }

    Box(modifier = Modifier.fillMaxSize().ixhOrganicScreenBackdrop()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IxhSubScreenTopBar(title = "Pengumuman Kelas", onBack = onBack)

            IxhOrganicModuleBanner(
                eyebrowTag = "Papan Informasi IX-H",
                title = "Pengumuman Resmi",
                subtitle = "${announcements.count { !it.isDraft }} pengumuman aktif • Maksimal 2 disematkan di Beranda.",
                iconType = IxhSystemIconType.NOTIFIKASI
            )

            val tabs = if (isSiswa) {
                listOf("Semua", "Penting", "Kegiatan")
            } else {
                listOf("Semua", "Penting", "Kegiatan", "Draf")
            }
            IxhSegmentedTabs(
                tabs = tabs,
                selectedIndex = filterTab.coerceAtMost(tabs.lastIndex),
                onTabSelected = { filterTab = it }
            )

            if (visibleList.isEmpty()) {
                IxhEmptyStateCard(
                    title = "Belum ada pengumuman.",
                    subtitle = "Pengumuman resmi kelas IX-H dari Admin atau Pengurus akan muncul di halaman ini.",
                    mascotState = BlobMascotState.IDLE,
                    actionText = if (!isSiswa) "+ Buat Pengumuman" else null,
                    onActionClick = if (!isSiswa) onNavigateCreate else null,
                    testTag = "announcements_empty_state"
                )
            } else {
                visibleList.forEach { item ->
                    val (tone, stripe) = when (item.category) {
                        "Penting" -> ChipTone.RED to IxhRed
                        "Kegiatan" -> ChipTone.YELLOW to IxhYellow
                        else -> ChipTone.BLUE to IxhBlue
                    }
                    IxhCard(
                        backgroundColor = if (item.isPinned) IxhYellowLight else IxhWhite,
                        borderColor = IxhInk,
                        hasHardShadow = item.isPinned,
                        leftStripeColor = stripe,
                        onClick = { onOpenDetail(item) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IxhStatusChip(text = item.category, tone = tone)
                                if (item.isPinned) {
                                    IxhStatusChip(text = "Disematkan", tone = ChipTone.OUTLINE_YELLOW)
                                }
                                if (item.isDraft) {
                                    IxhStatusChip(text = "Draf", tone = ChipTone.NEUTRAL)
                                }
                            }
                            Text(
                                text = item.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = IxhTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = IxhInk
                        )
                        Text(
                            text = item.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = IxhTextSecondary,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Oleh ${item.authorName} (${item.authorRole})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = IxhInk.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        if (!isSiswa) {
            IxhSculptedFab(
                icon = Icons.Outlined.Add,
                contentDescription = "Buat Pengumuman",
                onClick = onNavigateCreate,
                testTag = "announcement_fab_add",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp)
            )
        }
    }
}

@Composable
fun AnnouncementDetailScreen(
    activeUser: UserEntity,
    announcement: AnnouncementEntity?,
    onTogglePin: (AnnouncementEntity) -> Unit,
    onDelete: (AnnouncementEntity) -> Unit,
    onDownloadToast: (String) -> Unit,
    onBack: () -> Unit
) {
    val isSiswa = activeUser.role == UserRole.SISWA.name
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Detail Pengumuman", onBack = onBack)

        if (announcement == null) {
            IxhEmptyStateCard(
                title = "Pengumuman tidak ditemukan.",
                subtitle = "Pilih salah satu pengumuman pada daftar untuk membaca isi lengkapnya.",
                mascotState = BlobMascotState.IDLE
            )
        } else {
            IxhCard(
                backgroundColor = IxhYellow,
                borderColor = IxhInk,
                hasHardShadow = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IxhStatusChip(text = announcement.category, tone = ChipTone.RED)
                    if (announcement.isPinned) {
                        IxhStatusChip(text = "Disematkan di Beranda", tone = ChipTone.NEUTRAL)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = announcement.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
                Text(
                    text = "Oleh ${announcement.authorName} (${announcement.authorRole}) • ${announcement.timeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = IxhInk.copy(alpha = 0.8f)
                )
            }

            IxhCard(backgroundColor = IxhWhite, hasHardShadow = true) {
                Text(
                    text = announcement.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IxhInk,
                    lineHeight = 22.sp
                )
            }

            if (announcement.attachmentName.isNotBlank()) {
                IxhCard(
                    backgroundColor = IxhWhite,
                    onClick = { onDownloadToast("Mengunduh ${announcement.attachmentName}...") }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IxhCircleIcon(
                                icon = Icons.Outlined.PictureAsPdf,
                                bgColor = IxhRedBg,
                                iconTint = IxhRed
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = announcement.attachmentName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = IxhInk
                                )
                                Text(
                                    text = announcement.attachmentSize,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IxhTextSecondary
                                )
                            }
                        }
                        IxhStatusChip(text = "Unduh", tone = ChipTone.OUTLINE_YELLOW)
                    }
                }
            }

            if (!isSiswa) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IxhPrimaryButton(
                        text = if (announcement.isPinned) "Lepas Sematan" else "Sematkan (Maks 2)",
                        onClick = { onTogglePin(announcement) },
                        modifier = Modifier.weight(1f)
                    )
                    IxhSecondaryButton(
                        text = "Hapus",
                        isDanger = true,
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showDeleteConfirm && announcement != null) {
        val dialogDesign = LocalIxhDesign.current
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = dialogDesign.resolvedSurface,
            title = { Text("Hapus Pengumuman?", fontWeight = FontWeight.ExtraBold, color = dialogDesign.resolvedInk) },
            text = { Text("Pengumuman '${announcement.title}' akan dihapus dan tercatat di Log Aktivitas.", color = dialogDesign.resolvedTextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(announcement)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Ya, Hapus", color = dialogDesign.resolvedErrorText, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = dialogDesign.resolvedInk)
                }
            }
        )
    }
}

@Composable
fun AnnouncementFormScreen(
    authorName: String,
    authorRole: String,
    onSave: (title: String, content: String, category: String, isPinned: Boolean, isDraft: Boolean) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var catIdx by remember { mutableIntStateOf(0) }
    val cats = listOf("Penting", "Kegiatan", "Info")
    var isPinned by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Buat Pengumuman", onBack = onBack)

        IxhOrganicModuleBanner(
            eyebrowTag = "Terbitkan Info",
            title = "Siaran Kelas IX-H",
            subtitle = "Pengumuman aktif otomatis mengirim notifikasi ke seluruh anggota.",
            iconType = IxhSystemIconType.NOTIFIKASI
        )

        IxhSculptedSectionHeader(title = "Kategori Pengumuman")
        IxhSegmentedTabs(
            tabs = cats,
            selectedIndex = catIdx,
            onTabSelected = { catIdx = it }
        )

        IxhStyledTextField(
            value = title,
            onValueChange = { title = it },
            label = "Judul Pengumuman",
            placeholder = "Contoh: Kerja Bakti Jumat Bersih",
            testTag = "announcement_title_input"
        )

        IxhStyledTextField(
            value = content,
            onValueChange = { content = it },
            label = "Isi Pengumuman",
            placeholder = "Tulis detail informasi lengkap untuk siswa...",
            singleLine = false,
            minLines = 4,
            testTag = "announcement_content_input"
        )

        IxhCard(backgroundColor = IxhWhite) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sematkan di Beranda", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = IxhInk)
                    Text("Maksimal 2 pengumuman disematkan bersamaan", style = MaterialTheme.typography.bodySmall, color = IxhTextSecondary)
                }
                IxhNeubrutalToggle(checked = isPinned, onCheckedChange = { isPinned = it })
            }
        }

        errorMsg?.let {
            IxhAlertBanner(text = it, tone = ChipTone.RED)
        }

        IxhPrimaryButton(
            text = "Terbitkan & Kirim Notifikasi",
            onClick = {
                if (title.isBlank() || content.isBlank()) {
                    errorMsg = "Judul dan isi pengumuman wajib diisi sebelum diterbitkan."
                } else {
                    errorMsg = null
                    onSave(title.trim(), content.trim(), cats[catIdx], isPinned, false)
                }
            },
            testTag = "publish_announcement_button"
        )

        IxhSecondaryButton(
            text = "Simpan Sebagai Draf",
            onClick = {
                if (title.isBlank()) {
                    errorMsg = "Judul pengumuman wajib diisi untuk menyimpan draf."
                } else {
                    errorMsg = null
                    val finalContent = content.trim().ifBlank { "Draf belum diterbitkan." }
                    onSave(title.trim(), finalContent, cats[catIdx], false, true)
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// =========================================================================
// §22.4 NOTIFICATION CENTER (DEDUPLICATED EVENT STREAM + MULTI-CUE STATUS)
// =========================================================================

@Composable
fun NotificationsCenterScreen(
    notifications: List<NotificationEntity>,
    onMarkAllRead: () -> Unit,
    onDeleteRead: () -> Unit,
    onNotificationClick: (NotificationEntity) -> Unit,
    onDeleteSingle: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    var filterTab by remember { mutableIntStateOf(0) } // 0=Semua, 1=Belum Dibaca
    var selectedCategory by remember { mutableStateOf("Semua") }
    val categories = listOf("Semua", "Kas", "Tugas", "Jadwal", "Pengumuman", "Bot")
    val unreadCount = notifications.count { it.isUnread }

    val displayed = notifications.filter { item ->
        val matchesRead = if (filterTab == 1) item.isUnread else true
        val matchesCat = selectedCategory == "Semua" || item.category.equals(selectedCategory, ignoreCase = true)
        matchesRead && matchesCat
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(
            title = "Pusat Notifikasi",
            onBack = onBack,
            rightContent = {
                IxhStatusChip(
                    text = "Atur",
                    tone = ChipTone.OUTLINE_YELLOW,
                    modifier = Modifier.clickable(onClick = onOpenSettings)
                )
            }
        )

        IxhOrganicModuleBanner(
            eyebrowTag = "Aliran Event IX-H",
            title = if (unreadCount > 0) "$unreadCount Belum Dibaca" else "Semua Sudah Dibaca",
            subtitle = "Pemberitahuan kas, jadwal, tugas, & bot bebas duplikasi.",
            iconType = IxhSystemIconType.NOTIFIKASI,
            trailingContent = {
                IxhOrganicStatTile(
                    label = "Total",
                    value = "${notifications.size}",
                    accentColor = if (unreadCount > 0) IxhRedBg else IxhGreenBg,
                    valueColor = if (unreadCount > 0) IxhRed else IxhGreenText
                )
            }
        )

        IxhSegmentedTabs(
            tabs = listOf("Semua (${notifications.size})", "Belum Dibaca ($unreadCount)"),
            selectedIndex = filterTab,
            onTabSelected = { filterTab = it }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                IxhSculptedFilterChip(
                    label = cat,
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat }
                )
            }
        }

        var showConfirmDeleteRead by remember { mutableStateOf(false) }
        val readCount = notifications.count { !it.isUnread }
        if (showConfirmDeleteRead) {
            val design = LocalIxhDesign.current
            AlertDialog(
                onDismissRequest = { showConfirmDeleteRead = false },
                shape = RoundedCornerShape(28.dp),
                containerColor = design.resolvedSurface,
                title = { Text("Hapus Notifikasi Terbaca?", fontWeight = FontWeight.ExtraBold, color = design.resolvedInk) },
                text = { Text("Sebanyak $readCount notifikasi yang sudah dibaca akan dihapus dari daftar.", color = design.resolvedTextSecondary) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConfirmDeleteRead = false
                            onDeleteRead()
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Ya, Hapus", color = design.resolvedErrorText, fontWeight = FontWeight.ExtraBold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showConfirmDeleteRead = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Batal", color = design.resolvedTextSecondary)
                    }
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IxhSecondaryButton(
                text = "Tandai Dibaca",
                icon = Icons.Outlined.DoneAll,
                onClick = onMarkAllRead,
                enabled = unreadCount > 0,
                modifier = Modifier.weight(1f),
                testTag = "mark_all_notifications_read"
            )
            IxhSecondaryButton(
                text = "Hapus Dibaca",
                icon = Icons.Outlined.DeleteOutline,
                onClick = { showConfirmDeleteRead = true },
                enabled = readCount > 0,
                modifier = Modifier.weight(1f)
            )
        }

        IxhOrganicWaveDivider()

        if (displayed.isEmpty()) {
            IxhEmptyStateCard(
                title = "Belum ada notifikasi.",
                subtitle = "Semua pemberitahuan kas, jadwal, tugas, dan pengumuman kelas akan muncul secara otomatis tanpa duplikasi.",
                mascotState = BlobMascotState.SMILE,
                testTag = "notifications_empty_state"
            )
        } else {
            displayed.forEach { item ->
                val catStripe = when (item.category.lowercase()) {
                    "kas" -> IxhGreen
                    "tugas" -> IxhRed
                    "jadwal" -> IxhBlue
                    "pengumuman" -> IxhYellow
                    else -> IxhInk
                }
                IxhCard(
                    backgroundColor = if (item.isUnread) IxhYellowLight else IxhWhite,
                    borderColor = IxhInk,
                    hasHardShadow = item.isUnread,
                    leftStripeColor = if (item.isUnread) IxhYellow else catStripe,
                    onClick = { onNotificationClick(item) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IxhStatusChip(
                                text = item.category,
                                tone = if (item.isUnread) ChipTone.OUTLINE_YELLOW else ChipTone.NEUTRAL
                            )
                            IxhStatusChip(
                                text = if (item.isUnread) "BARU" else "DIBACA",
                                tone = if (item.isUnread) ChipTone.RED else ChipTone.GREEN
                            )
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(IxhRedBg)
                                .border(1.4.dp, IxhInk, RoundedCornerShape(8.dp))
                                .clickable { onDeleteSingle(item.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Hapus",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IxhRed
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = IxhInk
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = IxhTextSecondary
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "${item.dayGroup} • ${item.timeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = IxhInk.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationSettingsScreen(
    onSaveToast: (String) -> Unit,
    onBack: () -> Unit,
    initialTugas: Boolean = true,
    initialJadwal: Boolean = true,
    initialKas: Boolean = true,
    initialPengumuman: Boolean = true,
    onSavePreferences: ((Boolean, Boolean, Boolean, Boolean) -> Unit)? = null
) {
    var tugasOn by remember(initialTugas) { mutableStateOf(initialTugas) }
    var jadwalOn by remember(initialJadwal) { mutableStateOf(initialJadwal) }
    var kasOn by remember(initialKas) { mutableStateOf(initialKas) }
    var pengumumanOn by remember(initialPengumuman) { mutableStateOf(initialPengumuman) }

    val savePrefsAction: () -> Unit = {
        if (onSavePreferences != null) {
            onSavePreferences(tugasOn, jadwalOn, kasOn, pengumumanOn)
        } else {
            onSaveToast("Preferensi notifikasi berhasil disimpan")
            onBack()
        }
    }
    val requestNotifAndSave = rememberNotificationPermissionRequester(onResolved = savePrefsAction)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Pengaturan Notifikasi", onBack = onBack)

        IxhOrganicModuleBanner(
            eyebrowTag = "Preferensi Pengingat",
            title = "Atur Saluran Notifikasi",
            subtitle = "Pilih kategori peringatan yang aktif di perangkat ini.",
            iconType = IxhSystemIconType.NOTIFIKASI
        )

        IxhReminderReliabilityCard()

        IxhCard(backgroundColor = IxhWhite, hasHardShadow = true) {
            NotifToggleRow("Pengingat Tugas (H-1)", "Ingatkan sehari sebelum tenggat waktu", tugasOn) { tugasOn = it }
            NotifToggleRow("Jadwal Pelajaran (20.00 WIB)", "Pengingat buku & perlengkapan esok hari", jadwalOn) { jadwalOn = it }
            NotifToggleRow("Tagihan & Konfirmasi Kas", "Notifikasi saat tagihan terbit atau lunas", kasOn) { kasOn = it }
            NotifToggleRow("Pengumuman Penting Kelas", "Info mendadak dari Ketua Kelas / Wali Kelas", pengumumanOn) { pengumumanOn = it }
        }

        IxhPrimaryButton(
            text = "Simpan Preferensi Notifikasi",
            onClick = {
                if (tugasOn || jadwalOn || kasOn || pengumumanOn) {
                    requestNotifAndSave()
                } else {
                    savePrefsAction()
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun NotifToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val design = LocalIxhDesign.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = design.resolvedInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = design.resolvedTextSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        IxhNeubrutalToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

// =========================================================================
// STORYBOARD 07 & 31: PROFIL & AKUN, PENGATURAN, GANTI TEMA, OFFLINE-FIRST VPS SYNC
// =========================================================================

@Composable
fun ProfileMainScreen(
    activeUser: UserEntity,
    onSwitchPersona: (String) -> Unit,
    onNavigate: (AppScreenRoute) -> Unit,
    onStartTourAgain: () -> Unit,
    onBack: () -> Unit,
    onLogout: (() -> Unit)? = null
) {
    val isAdmin = activeUser.role == UserRole.ADMIN.name
    val isPengurus = activeUser.role == UserRole.PENGURUS.name
    var showLogoutDialog by remember { mutableStateOf(false) }
    val idPassShape = RoundedCornerShape(topStart = 28.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 34.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Profil & Akun", onBack = onBack)

        // Signature Organic Student/Officer ID Pass
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neubrutalShadow(enabled = true, cornerRadius = 24.dp, offsetY = 5.dp, offsetX = 3.5.dp)
                .clip(idPassShape)
                .background(IxhYellow, idPassShape)
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val upperWave = Path().apply {
                        moveTo(w * 0.40f, 0f)
                        cubicTo(w * 0.58f, h * 0.24f, w * 0.78f, h * 0.16f, w, h * 0.48f)
                        lineTo(w, 0f)
                        close()
                    }
                    drawPath(upperWave, color = IxhPopPink.copy(alpha = 0.72f))

                    val lowerWave = Path().apply {
                        moveTo(0f, h * 0.70f)
                        cubicTo(w * 0.34f, h * 0.56f, w * 0.68f, h * 0.88f, w, h * 0.62f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(lowerWave, color = IxhPopSky.copy(alpha = 0.45f))
                    val contour = Path().apply {
                        moveTo(0f, h * 0.70f)
                        cubicTo(w * 0.34f, h * 0.56f, w * 0.68f, h * 0.88f, w, h * 0.62f)
                    }
                    drawPath(contour, color = IxhInk.copy(alpha = 0.20f), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
                }
                .border(2.6.dp, IxhInk, idPassShape)
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .neubrutalShadow(enabled = true, cornerRadius = 18.dp, offsetY = 3.dp, offsetX = 2.2.dp)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 22.dp))
                                .background(IxhCream)
                                .border(2.4.dp, IxhInk, RoundedCornerShape(topStart = 20.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeUser.fullName.take(2).uppercase(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IxhInk
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(IxhInk)
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (activeUser.subRoleTitle.isNotBlank()) "${activeUser.role} • ${activeUser.subRoleTitle}".uppercase() else activeUser.role.uppercase(),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = IxhYellow
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = activeUser.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = IxhInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "@${activeUser.username} • Absen ${"%02d".format(activeUser.absenNo)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = IxhInk.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IxhBlobMascotSlot(
                        slotStyle = IxhBlobSlotStyle.APP_BADGE_3D,
                        size = 44.dp
                    )
                }

                // Embedded quick metadata + action dock
                val profileDesign = LocalIxhDesign.current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(profileDesign.resolvedSurface)
                        .border(2.dp, profileDesign.resolvedOutline, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("NOMOR WHATSAPP", fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = profileDesign.resolvedTextSecondary)
                        Text(
                            text = formatIndonesianWaPhone(activeUser.phoneWa).ifBlank { "Belum diatur" },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = profileDesign.resolvedInk
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    val effectiveStatus = activeUser.waStatus.ifBlank { WaNumberStatus.VALID.name }
                    IxhStatusChip(
                        text = formatWaStatusLabel(effectiveStatus),
                        tone = if (effectiveStatus == WaNumberStatus.VALID.name) ChipTone.GREEN else ChipTone.YELLOW
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IxhSecondaryButton(
                        text = "Edit Profil & WA",
                        icon = Icons.Outlined.Edit,
                        onClick = { onNavigate(AppScreenRoute.PROFILE_EDIT) },
                        modifier = Modifier.weight(1f)
                    )
                    IxhSecondaryButton(
                        text = "Ganti Tema",
                        icon = Icons.Outlined.Palette,
                        onClick = { onNavigate(AppScreenRoute.SETTINGS_APPEARANCE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        IxhOrganicWaveDivider()

        IxhSculptedSectionHeader(title = "Pencarian Cepat")
        ProfileMenuRow("Pencarian Global IX-H", "Cari siswa, jadwal, tugas, kas & pengumuman", Icons.Outlined.Search) {
            onNavigate(AppScreenRoute.GLOBAL_SEARCH)
        }

        if (isAdmin || isPengurus) {
            IxhSculptedSectionHeader(title = "Manajemen Kelas & Bot")
            ProfileMenuRow("Panel Bot WhatsApp (WangLinMD)", "Status sesi, kirim laporan & template", Icons.Outlined.SmartToy) {
                onNavigate(AppScreenRoute.BOT_PANEL)
            }
            if (isAdmin) {
                ProfileMenuRow("Manajemen Pengguna Kelas IX-H", "Kelola akun, role & status nomor WhatsApp", Icons.Outlined.Group) {
                    onNavigate(AppScreenRoute.USER_MANAGEMENT_LIST)
                }
                ProfileMenuRow("Backup & Restore Database", "Cadangkan & pulihkan snapshot JSON terverifikasi SHA-256", Icons.Outlined.Backup) {
                    onNavigate(AppScreenRoute.BACKUP_RESTORE)
                }
                ProfileMenuRow("Log Aktivitas Permanen (Audit Log)", "Audit semua perubahan kas, absensi, backup & role", Icons.Outlined.History) {
                    onNavigate(AppScreenRoute.ACTIVITY_LOGS)
                }
            }
            ProfileMenuRow(
                title = "Pengaturan Kelas IX-H",
                subtitle = if (isAdmin) "Ubah kas bawaan Rp6.000 & target hadir 90%" else "Hanya baca (Dikelola Admin)",
                icon = Icons.Outlined.Settings
            ) {
                onNavigate(AppScreenRoute.CLASS_SETTINGS)
            }
        }

        IxhSculptedSectionHeader(title = "Pengaturan & Bantuan")
        ProfileMenuRow("Ganti Tema & Tampilan", "Hybrid Neubrutalism • Liquid Glass (Enteng)", Icons.Outlined.Palette) {
            onNavigate(AppScreenRoute.SETTINGS_APPEARANCE)
        }
        ProfileMenuRow("Offline-First & Sinkronisasi VPS", "Antrean sinkronisasi lokal Room & endpoint REST API", Icons.Outlined.CloudSync) {
            onNavigate(AppScreenRoute.SETTINGS_VPS_SYNC)
        }
        ProfileMenuRow("Keamanan & Ubah Password", "Ganti password akun & sesi perangkat", Icons.Outlined.Security) {
            onNavigate(AppScreenRoute.SETTINGS_SECURITY)
        }
        ProfileMenuRow("Pusat Bantuan (FAQ)", "Cari panduan kas, absensi, atau perintah STOP", Icons.AutoMirrored.Outlined.HelpOutline) {
            onNavigate(AppScreenRoute.HELP_CENTER)
        }
        ProfileMenuRow("Ulangi Tur Panduan Aplikasi", "Tampilkan kembali coachmark langkah demi langkah", Icons.Outlined.Explore) {
            onStartTourAgain()
        }

        IxhSecondaryButton(
            text = "Keluar dari Akun",
            icon = Icons.AutoMirrored.Outlined.Logout,
            isDanger = true,
            onClick = { showLogoutDialog = true }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showLogoutDialog) {
        val design = LocalIxhDesign.current
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = design.resolvedSurface,
            title = { Text("Keluar dari IX-H Hub?", fontWeight = FontWeight.ExtraBold, color = design.resolvedInk) },
            text = { Text("Data kelas tetap aman tersimpan di database lokal. Anda dapat masuk kembali kapan saja.", color = design.resolvedTextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        if (onLogout != null) onLogout() else onNavigate(AppScreenRoute.LOGOUT_SUCCESS)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Ya, Keluar", color = design.resolvedErrorText, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = design.resolvedTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val design = LocalIxhDesign.current
    IxhCard(
        backgroundColor = IxhWhite,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IxhCircleIcon(icon = icon, bgColor = design.resolvedYellowSoft, iconTint = design.resolvedInk, size = 38.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = design.resolvedInk)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = design.resolvedTextSecondary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(design.resolvedSurfaceMuted)
                    .border(1.6.dp, design.resolvedOutline, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = "Buka $title",
                    tint = design.resolvedInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ProfileEditScreen(
    activeUser: UserEntity,
    onSaveProfile: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var fullName by remember(activeUser) { mutableStateOf(activeUser.fullName) }
    var phoneWa by remember(activeUser) { mutableStateOf(activeUser.phoneWa) }
    var profileError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Edit Profil Saya", onBack = onBack)

        IxhOrganicModuleBanner(
            eyebrowTag = "Identitas Anggota",
            title = "@${activeUser.username}",
            subtitle = "Perbarui nama tampilan & nomor WhatsApp penerima laporan.",
            iconType = IxhSystemIconType.PROFIL
        )

        IxhStyledTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = "Nama Lengkap",
            placeholder = "Nama sesuai absen kelas"
        )

        IxhStyledTextField(
            value = phoneWa,
            onValueChange = { phoneWa = it },
            label = "Nomor WhatsApp Aktif",
            placeholder = "0812xxxxxxxx"
        )

        IxhAlertBanner(
            text = "Nomor WhatsApp otomatis dinormalisasi ke format +62 untuk keperluan laporan kelas.",
            tone = ChipTone.BLUE
        )

        profileError?.let {
            IxhAlertBanner(text = it, tone = ChipTone.RED)
        }

        IxhPrimaryButton(
            text = "Simpan Perubahan Profil",
            onClick = {
                if (fullName.trim().length < 3) {
                    profileError = "Nama lengkap minimal 3 karakter."
                } else {
                    profileError = null
                    onSaveProfile(fullName.trim(), phoneWa.trim())
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SettingsAppearanceScreen(
    currentStyle: VisualThemeStyle,
    darkTheme: Boolean,
    lowRamSolidMode: Boolean,
    onApplyTheme: (VisualThemeStyle, Boolean, Boolean) -> Unit,
    onBack: () -> Unit,
    glassEffectEnabled: Boolean = true,
    isLowRamHardware: Boolean = false,
    onApplyGlassTheme: ((VisualThemeStyle, Boolean, Boolean, Boolean) -> Unit)? = null
) {
    var selectedStyle by remember(currentStyle) { mutableStateOf(currentStyle) }
    var isDark by remember(darkTheme) { mutableStateOf(darkTheme) }
    var isLowRam by remember(lowRamSolidMode) { mutableStateOf(lowRamSolidMode) }
    var isGlassEffect by remember(glassEffectEnabled, isLowRamHardware) {
        mutableStateOf(if (isLowRamHardware) false else glassEffectEnabled)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Ganti Tema & Tampilan", onBack = onBack)

        IxhOrganicModuleBanner(
            eyebrowTag = "Personalisasi UI",
            title = "Gaya Visual IX-H Hub",
            subtitle = "Pilih gaya tampilan utama dan mode hemat memori.",
            iconType = IxhSystemIconType.BERANDA
        )

        IxhSculptedSectionHeader(title = "Pilih Gaya Desain")

        // Option 1: Hybrid Premium Neubrutalism (Bawaan)
        val isNeu = selectedStyle == VisualThemeStyle.NEUBRUTALISM
        val design = LocalIxhDesign.current
        IxhCard(
            backgroundColor = if (isNeu) design.resolvedYellowSoft else design.resolvedSurface,
            borderColor = design.resolvedOutline,
            hasHardShadow = isNeu,
            leftStripeColor = if (isNeu) IxhYellow else design.resolvedSurfaceMuted,
            onClick = { selectedStyle = VisualThemeStyle.NEUBRUTALISM }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Hybrid Neubrutalism",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = design.resolvedInk,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IxhStatusChip(text = "Sangat Ringan", tone = ChipTone.GREEN)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Garis tepi tegas, bayangan taktil, dan aksen warna pop Neubrutalism (Kuning, Mint, Biru, Koral & Lavender).",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(IxhYellow).border(1.8.dp, design.resolvedOutline, CircleShape))
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(IxhPopMint).border(1.8.dp, design.resolvedOutline, CircleShape))
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(IxhPopSky).border(1.8.dp, design.resolvedOutline, CircleShape))
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(IxhPopCoral).border(1.8.dp, design.resolvedOutline, CircleShape))
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(IxhPopLavender).border(1.8.dp, design.resolvedOutline, CircleShape))
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                IxhStatusChip(
                    text = if (isNeu) "Aktif ✓" else "Pilih",
                    tone = if (isNeu) ChipTone.OUTLINE_YELLOW else ChipTone.NEUTRAL
                )
            }
        }

        // Option 2: Liquid Glass (Enteng)
        val isGlass = selectedStyle == VisualThemeStyle.LIQUID_GLASS
        IxhCard(
            backgroundColor = if (isGlass) design.resolvedInfoBg else design.resolvedSurface,
            borderColor = design.resolvedOutline,
            hasHardShadow = isGlass,
            leftStripeColor = if (isGlass) IxhBlue else design.resolvedSurfaceMuted,
            onClick = { selectedStyle = VisualThemeStyle.LIQUID_GLASS }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Liquid Glass (Enteng)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = design.resolvedInk,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IxhStatusChip(text = "Modern", tone = ChipTone.BLUE)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Kartu kaca semi-transparan, sudut membulat lembut, dan bilah navigasi melayang.",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(design.resolvedInfoBg).border(1.8.dp, design.resolvedOutline, CircleShape))
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(design.resolvedSurface).border(1.8.dp, design.resolvedOutline, CircleShape))
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(IxhYellow).border(1.8.dp, design.resolvedOutline, CircleShape))
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                IxhStatusChip(
                    text = if (isGlass) "Aktif ✓" else "Pilih",
                    tone = if (isGlass) ChipTone.BLUE else ChipTone.NEUTRAL
                )
            }
        }

        IxhCard(backgroundColor = design.resolvedSurface, hasHardShadow = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mode Gelap (Dark Mode)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedInk
                    )
                    Text(
                        text = "Nyaman di mata saat malam hari dengan kontras terjaga.",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IxhNeubrutalToggle(checked = isDark, onCheckedChange = { isDark = it })
            }
        }

        IxhCard(backgroundColor = design.resolvedSurface, hasHardShadow = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mode Hemat RAM (HP RAM ≤ 2 GB)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedInk
                    )
                    Text(
                        text = if (isLowRamHardware) {
                            "Aktif otomatis: perangkat terdeteksi low-RAM (ActivityManager.isLowRamDevice)."
                        } else {
                            "Matikan efek transparan & animasi maskot untuk perangkat entry-level."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IxhNeubrutalToggle(
                    checked = isLowRam,
                    onCheckedChange = { enabled ->
                        isLowRam = enabled
                        if (enabled) isGlassEffect = false
                    }
                )
            }
        }

        val currentView = LocalView.current
        val previewTier = IxhLiquidGlassSupport.resolveRenderTier(
            sdkInt = Build.VERSION.SDK_INT,
            isGlassTheme = selectedStyle == VisualThemeStyle.LIQUID_GLASS,
            glassEffectEnabled = isGlassEffect,
            lowRamSolidMode = isLowRam,
            isLowRamDevice = isLowRamHardware,
            isHardwareAccelerated = currentView.isHardwareAccelerated,
            hasKyantBackdrop = true,
            hasCompatBackdrop = true
        )
        IxhCard(backgroundColor = design.resolvedSurface, hasHardShadow = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Efek kaca",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = design.resolvedInk
                        )
                        IxhStatusChip(
                            text = previewTier.displayLabel,
                            tone = if (previewTier.name == "SIMPLE_FALLBACK") ChipTone.NEUTRAL else ChipTone.BLUE
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = when {
                            isLowRamHardware -> "Dimatikan otomatis karena perangkat low-RAM (menggunakan fallback kaca sederhana)."
                            isLowRam -> "Dinonaktifkan saat Mode Hemat RAM aktif; fallback kaca sederhana digunakan."
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                                "Android 13+: menggunakan Kyant0 Backdrop dengan shader refraksi & blur pada bilah navigasi."
                            else ->
                                "Android 8–12: menggunakan compatibility magnifier GraphicsLayer (1,2x) & blur khusus API 31+."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IxhNeubrutalToggle(
                    checked = isGlassEffect && !isLowRamHardware && !isLowRam,
                    onCheckedChange = { checked ->
                        if (!isLowRamHardware) {
                            isGlassEffect = checked
                            if (checked) {
                                isLowRam = false
                                selectedStyle = VisualThemeStyle.LIQUID_GLASS
                            }
                        }
                    },
                    modifier = Modifier.testTag("glass_effect_toggle")
                )
            }
        }

        // Pratinjau interaktif lensa kaca pembesar (elemen kaca berat ke-2 hanya saat pratinjau di layar ini)
        val previewTokens = design.copy(
            style = selectedStyle,
            darkMode = isDark,
            lowRamSolidMode = isLowRam,
            glassEffectEnabled = isGlassEffect && !isLowRamHardware && !isLowRam,
            isLowRamHardware = isLowRamHardware
        )
        CompositionLocalProvider(LocalIxhDesign provides previewTokens) {
            val previewKyant = rememberLayerBackdrop()
            val previewCompat = rememberIxhCompatBackdropState()
            var containerW by remember { mutableStateOf(0f) }
            var containerH by remember { mutableStateOf(0f) }
            var dragOffset by remember { mutableStateOf(Offset.Zero) }
            val lensShape = RoundedCornerShape(24.dp)

            IxhCard(backgroundColor = design.resolvedSurface, hasHardShadow = false) {
                Text(
                    text = "PRATINJAU LENSA KACA INTERAKTIF (GESER KAPSUL)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .onSizeChanged {
                            containerW = it.width.toFloat()
                            containerH = it.height.toFloat()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (previewTokens.shouldUseKyantBackdrop(Build.VERSION.SDK_INT)) {
                                    Modifier.layerBackdrop(previewKyant)
                                } else {
                                    Modifier
                                }
                            )
                            .ixhCompatBackdropSource(
                                state = previewCompat,
                                enabled = previewTokens.shouldUseCompatMagnifier(Build.VERSION.SDK_INT)
                            )
                            .background(if (isDark) Color(0xFF1F1D26) else IxhCream)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IxhStatusChip(text = "IX-H", tone = ChipTone.YELLOW)
                        IxhStatusChip(text = "ABSENSI", tone = ChipTone.GREEN)
                        IxhStatusChip(text = "KAS", tone = ChipTone.BLUE)
                        IxhStatusChip(text = "TUGAS", tone = ChipTone.RED)
                    }

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt())
                            }
                            .size(width = 186.dp, height = 56.dp)
                            .clip(lensShape)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = { dragOffset = Offset.Zero },
                                    onDragCancel = { dragOffset = Offset.Zero }
                                ) { change, dragAmount ->
                                    change.consume()
                                    val maxDx = (containerW * 0.25f).coerceAtLeast(24f)
                                    val maxDy = (containerH * 0.18f).coerceAtLeast(12f)
                                    dragOffset = Offset(
                                        x = (dragOffset.x + dragAmount.x).coerceIn(-maxDx, maxDx),
                                        y = (dragOffset.y + dragAmount.y).coerceIn(-maxDy, maxDy)
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        IxhAdaptiveGlassLayer(
                            shape = lensShape,
                            surfaceTint = if (isDark) {
                                Color(0xFF201E26).copy(alpha = 0.44f)
                            } else {
                                Color.White.copy(alpha = 0.34f)
                            },
                            blurDp = 16.dp,
                            refractionHeightDp = 14.dp,
                            refractionAmountDp = 28.dp,
                            magnifyScale = 1.20f,
                            gestureFocalOffset = dragOffset * 0.35f,
                            overrideKyantBackdrop = previewKyant,
                            overrideCompatBackdrop = previewCompat,
                            modifier = Modifier.matchParentSize()
                        )
                        Text(
                            text = when {
                                selectedStyle == VisualThemeStyle.NEUBRUTALISM -> "Mode Neubrutalism"
                                previewTier.name == "KYANT_SHADER_API33" -> "Kyant0 Shader & Lens"
                                previewTier.name == "COMPAT_MAGNIFIER_API26_32" -> "Lensa Kaca 1,2x"
                                else -> "Fallback Sederhana"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) Color.White else IxhInk
                        )
                    }
                }
            }
        }

        IxhPrimaryButton(
            text = "Terapkan Tema Sekarang",
            onClick = {
                val effectiveGlass = isGlassEffect && !isLowRamHardware && !isLowRam
                if (onApplyGlassTheme != null) {
                    onApplyGlassTheme(selectedStyle, isDark, isLowRam, effectiveGlass)
                } else {
                    onApplyTheme(selectedStyle, isDark, isLowRam)
                }
                onBack()
            },
            testTag = "apply_theme_button"
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SettingsSecurityScreen(
    onSavePasswordToast: (String) -> Unit,
    onBack: () -> Unit,
    onChangePassword: ((oldPass: String, newPass: String, onError: (String) -> Unit) -> Unit)? = null
) {
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var oldVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Keamanan & Password", onBack = onBack)

        IxhOrganicModuleBanner(
            eyebrowTag = "Keamanan Akun",
            title = "Ubah Password Akun",
            subtitle = "Gunakan kombinasi huruf & angka minimal 8 karakter.",
            iconType = IxhSystemIconType.PROFIL
        )

        IxhPasswordField(
            value = oldPass,
            onValueChange = { oldPass = it; errorMsg = null },
            passwordVisible = oldVisible,
            onTogglePasswordVisible = { oldVisible = !oldVisible },
            placeholder = "Password Saat Ini"
        )
        IxhPasswordField(
            value = newPass,
            onValueChange = { newPass = it; errorMsg = null },
            passwordVisible = newVisible,
            onTogglePasswordVisible = { newVisible = !newVisible },
            placeholder = "Password Baru (Min. 8 karakter huruf & angka)"
        )
        IxhPasswordField(
            value = confirmPass,
            onValueChange = { confirmPass = it; errorMsg = null },
            passwordVisible = confirmVisible,
            onTogglePasswordVisible = { confirmVisible = !confirmVisible },
            placeholder = "Ulangi Password Baru"
        )

        errorMsg?.let {
            IxhAlertBanner(text = it, tone = ChipTone.RED)
        }

        IxhPrimaryButton(
            text = "Perbarui Password",
            onClick = {
                when {
                    oldPass.isBlank() -> errorMsg = "Password saat ini wajib diisi."
                    !PasswordSecurity.isStrongEnough(newPass) -> errorMsg = "Password baru minimal 8 karakter kombinasi huruf dan angka."
                    newPass != confirmPass -> errorMsg = "Konfirmasi password baru tidak cocok."
                    onChangePassword != null -> {
                        errorMsg = null
                        onChangePassword(oldPass, newPass) { msg -> errorMsg = msg }
                    }
                    else -> {
                        onSavePasswordToast("Password akun berhasil diperbarui")
                        onBack()
                    }
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// =========================================================================
// §22.5 OFFLINE-FIRST & VPS SYNCHRONIZATION SCREEN
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsVpsSyncScreen(
    botState: BotConnectionState,
    syncQueue: List<SyncQueueEntity> = emptyList(),
    onSaveVpsConfig: (String, String) -> Unit,
    onSyncNow: () -> Unit,
    onClearSyncedQueue: () -> Unit = {},
    onBack: () -> Unit,
    activeUserRole: String = UserRole.ADMIN.name,
    queueUiState: SyncQueueUiState = SyncQueueUiState(isLoading = false),
    onRetryQueue: () -> Unit = {}
) {
    var baseUrl by remember(botState.vpsBaseUrl) { mutableStateOf(botState.vpsBaseUrl) }
    var apiKey by remember(botState.vpsApiKey) { mutableStateOf(botState.vpsApiKey) }
    var showConfirmClear by remember { mutableStateOf(false) }
    var visibleQueueLimit by remember { mutableIntStateOf(15) }
    val isAdmin = activeUserRole == UserRole.ADMIN.name
    val pendingCount = syncQueue.count { it.status == "PENDING" }
    val failedCount = syncQueue.count { it.status == "FAILED" }
    val syncedCount = syncQueue.count { it.status == "SYNCED" }
    val design = LocalIxhDesign.current
    val urlInlineError = remember(baseUrl) {
        if (baseUrl.isBlank()) null
        else VpsNetworkClient.validateAndNormalizeVpsUrl(baseUrl).exceptionOrNull()?.message
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = design.resolvedSurface,
            title = { Text("Bersihkan Antrean Tersinkron?", fontWeight = FontWeight.ExtraBold, color = design.resolvedInk) },
            text = { Text("Sebanyak $syncedCount item yang sudah SYNCED akan dihapus dari riwayat antrean lokal.", color = design.resolvedTextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmClear = false
                        onClearSyncedQueue()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Bersihkan", color = design.resolvedErrorText, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmClear = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = design.resolvedTextSecondary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(
            title = "Offline-First & Sinkronisasi VPS",
            onBack = onBack,
            rightContent = {
                IxhStatusChip(
                    text = if (pendingCount > 0) "$pendingCount Pending" else "Lokal Aman",
                    tone = if (pendingCount > 0) ChipTone.YELLOW else ChipTone.GREEN
                )
            }
        )

        IxhOrganicModuleBanner(
            eyebrowTag = "Sinkronisasi VPS",
            title = "Antrean Data Lokal",
            subtitle = "Semua perubahan tersimpan di Room & siap sinkronisasi idempoten.",
            iconType = IxhSystemIconType.BOT
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IxhOrganicStatTile(
                label = "Pending",
                value = "$pendingCount",
                accentColor = IxhYellowLight,
                modifier = Modifier.weight(1f)
            )
            IxhOrganicStatTile(
                label = "Tersinkron",
                value = "$syncedCount",
                accentColor = IxhGreenBg,
                valueColor = IxhGreenText,
                modifier = Modifier.weight(1f)
            )
        }

        IxhAlertBanner(
            title = "Arsitektur Offline-First (Room SQLite + Idempotent Queue)",
            text = "Semua perubahan absensi, kas, jadwal, tugas, dan pengumuman langsung tersimpan di Room dan dicatat dalam antrean sinkronisasi lokal dengan idempotency key unik.",
            tone = ChipTone.GREEN
        )

        if (!isAdmin) {
            IxhAlertBanner(
                title = "Mode Hanya-Baca (Hanya Admin)",
                text = "Hanya Admin Kelas yang dapat mengubah URL endpoint, token API VPS, atau membersihkan antrean sinkronisasi.",
                tone = ChipTone.YELLOW
            )
        }

        IxhStyledTextField(
            value = baseUrl,
            onValueChange = { if (isAdmin) baseUrl = it },
            label = "Endpoint URL Server VPS",
            placeholder = "Contoh: https://api.ixh-spensari.my.id/v1",
            enabled = isAdmin && !botState.isSyncing,
            testTag = "vps_url_input"
        )
        if (urlInlineError != null) {
            Text(
                text = urlInlineError,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = design.resolvedErrorText,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        IxhStyledTextField(
            value = apiKey,
            onValueChange = { if (isAdmin) apiKey = it },
            label = "Bearer Token / API Key VPS",
            placeholder = "Masukkan bearer token VPS",
            enabled = isAdmin && !botState.isSyncing,
            visualTransformation = PasswordVisualTransformation(),
            testTag = "vps_token_input"
        )

        IxhCard(backgroundColor = design.resolvedSurface) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "STATUS SINKRONISASI TERAKHIR",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk
                )
                if (botState.isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = design.resolvedInk
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = botState.lastVpsSyncStatus.ifBlank { "Menunggu sinkronisasi VPS." },
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = if (botState.lastVpsSyncError != null) design.resolvedErrorText else design.resolvedInk
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IxhStatusChip(text = "Pending: $pendingCount", tone = ChipTone.YELLOW)
                if (failedCount > 0) {
                    IxhStatusChip(text = "Gagal: $failedCount", tone = ChipTone.RED)
                }
                IxhStatusChip(text = "Tersinkron: $syncedCount", tone = ChipTone.GREEN)
            }
        }

        val syncErr = botState.lastVpsSyncError
        if (!syncErr.isNullOrBlank()) {
            IxhCard(
                backgroundColor = design.resolvedErrorBg,
                borderColor = IxhRed
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = "Peringatan sinkronisasi VPS",
                        tint = design.resolvedErrorText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = syncErr,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = design.resolvedErrorText
                    )
                }
                if (isAdmin) {
                    Spacer(modifier = Modifier.height(8.dp))
                    IxhSecondaryButton(
                        text = "Coba Lagi Sinkronisasi",
                        icon = Icons.Outlined.Refresh,
                        enabled = !botState.isSyncing,
                        onClick = {
                            onSaveVpsConfig(baseUrl, apiKey)
                            onSyncNow()
                        },
                        testTag = "vps_retry_sync_button"
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IxhPrimaryButton(
                text = if (botState.isSyncing) "Menyinkronkan..." else "Simpan & Sinkronkan ke VPS",
                onClick = {
                    onSaveVpsConfig(baseUrl, apiKey)
                    onSyncNow()
                },
                enabled = isAdmin && !botState.isSyncing,
                modifier = Modifier.weight(1f),
                testTag = "sync_vps_now_button"
            )
            if (syncedCount > 0 && isAdmin) {
                IxhSecondaryButton(
                    text = "Bersihkan ($syncedCount)",
                    enabled = !botState.isSyncing,
                    onClick = { showConfirmClear = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        IxhCard(backgroundColor = IxhYellowLight, borderColor = IxhInk, hasHardShadow = true) {
            Text(
                text = "KEBIJAKAN RESOLUSI KONFLIK DATA (§22.5)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = design.resolvedInk
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "• Kas & Transaksi: APPEND_LEDGER (Buku besar append-only, tidak pernah ditimpa diam-diam)\n" +
                    "• Absensi & Pengguna: SERVER_AUTHORITATIVE_MERGE (Rekonsiliasi aman dengan jejak audit)\n" +
                    "• Jadwal, Tugas & Pengumuman: LAST_WRITE_WINS (Berdasarkan timestamp pembaruan)",
                style = MaterialTheme.typography.bodySmall,
                color = design.resolvedInk
            )
        }

        IxhSculptedSectionHeader(title = "Antrean Sinkronisasi Lokal (${syncQueue.size})")

        val queueErr = queueUiState.errorMessage
        if (queueUiState.isLoading && syncQueue.isEmpty()) {
            IxhCard(backgroundColor = design.resolvedSurface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.2.dp, color = design.resolvedInk)
                    Text(
                        text = "Memuat antrean sinkronisasi lokal...",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = design.resolvedTextSecondary
                    )
                }
            }
        } else if (!queueErr.isNullOrBlank()) {
            IxhCard(backgroundColor = design.resolvedErrorBg, borderColor = IxhRed) {
                Text(
                    text = queueErr,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = design.resolvedErrorText
                )
                Spacer(modifier = Modifier.height(8.dp))
                IxhSecondaryButton(
                    text = "Coba Lagi Muat Antrean",
                    icon = Icons.Outlined.Refresh,
                    onClick = onRetryQueue,
                    testTag = "vps_retry_queue_button"
                )
            }
        } else if (syncQueue.isEmpty()) {
            IxhEmptyStateCard(
                title = "Antrean sinkronisasi kosong.",
                subtitle = "Perubahan data lokal baru akan otomatis masuk ke antrean ini hingga disinkronkan ke VPS.",
                mascotState = BlobMascotState.SMILE
            )
        } else {
            val visibleItems = syncQueue.take(visibleQueueLimit)
            visibleItems.forEach { item ->
                val (tone, stripe) = when (item.status) {
                    "SYNCED" -> ChipTone.GREEN to IxhGreen
                    "FAILED" -> ChipTone.RED to IxhRed
                    else -> ChipTone.YELLOW to IxhYellow
                }
                IxhCard(backgroundColor = design.resolvedSurface, leftStripeColor = stripe) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IxhStatusChip(
                            text = "${item.entityType.ifBlank { "Data" }} • ${item.operation.ifBlank { "UPDATE" }}",
                            tone = ChipTone.OUTLINE_YELLOW
                        )
                        IxhStatusChip(text = item.status.ifBlank { "PENDING" }, tone = tone)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.summary.ifBlank { "Perubahan data lokal" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedInk
                    )
                    Text(
                        text = "Pelaku: ${item.actorName.ifBlank { "Lokal" }} • Aturan: ${item.conflictRule.ifBlank { "LAST_WRITE_WINS" }} • ID: ${item.eventId.takeLast(12)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = design.resolvedTextSecondary
                    )
                    if (item.lastError.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Catatan terakhir: ${item.lastError}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = design.resolvedErrorText
                        )
                    }
                }
            }
            if (syncQueue.size > visibleQueueLimit) {
                IxhSecondaryButton(
                    text = "Tampilkan Lebih Banyak (${syncQueue.size - visibleQueueLimit} tersisa)",
                    onClick = { visibleQueueLimit += 15 }
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun LogoutSuccessScreen(
    onLoginAgain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IxhCard(
            backgroundColor = IxhYellowLight,
            borderColor = IxhInk,
            hasHardShadow = true,
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(106.dp)
                        .neubrutalShadow(enabled = true, cornerRadius = 24.dp, offsetY = 3.5.dp, offsetX = 2.5.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 30.dp))
                        .background(IxhWhite)
                        .border(2.5.dp, IxhInk, RoundedCornerShape(topStart = 28.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 30.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    IxhBlobMascot(expression = BlobExpression.SMILE_HAPPY, size = 86.dp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Berhasil Keluar",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Sampai jumpa kembali di IX-H Hub • SMP Spensari!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IxhTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                IxhPrimaryButton(
                    text = "Masuk Kembali ke Akun",
                    onClick = onLoginAgain
                )
            }
        }
    }
}

// =========================================================================
// STORYBOARD 32C: PUSAT BANTUAN (LIVE SEARCH >= 2 HURUF + HIGHLIGHT KUNING)
// =========================================================================

data class HelpTopicItem(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val steps: List<String>,
    val forAdminOnly: Boolean = false
)

private val HELP_TOPICS = listOf(
    HelpTopicItem(
        id = "tagihan",
        title = "Cara Membuat & Mengirim Tagihan Kas via WhatsApp",
        category = "Kas & Tagihan",
        summary = "Panduan membuat periode kas Rp6.000 dan mengirim pengingat WA otomatis ke nomor siswa yang valid.",
        steps = listOf(
            "Buka tab Kas di bilah navigasi bawah, lalu pilih sub-tab Tagihan.",
            "Ketuk tombol '+ Tagihan' dan isi nama periode kas mingguan.",
            "Periksa pratinjau pesan WhatsApp personal dan pastikan nomor bermasalah dilewati otomatis.",
            "Ketuk 'Buat Tagihan & Kirim WA'. Bot akan mengirim pesan dengan jeda acak 8–20 detik."
        )
    ),
    HelpTopicItem(
        id = "lunas",
        title = "Cara Konfirmasi Pembayaran Kas Siswa (Tandai Lunas)",
        category = "Kas & Tagihan",
        summary = "Saat siswa ditandai Lunas, saldo Kas Terkonfirmasi otomatis bertambah tanpa input dua kali.",
        steps = listOf(
            "Buka tab Kas → sub-tab Tagihan, lalu ketuk nama siswa yang sudah membayar.",
            "Periksa bukti pesan WhatsApp jika siswa membayar via Transfer atau QRIS.",
            "Pilih metode pembayaran (Tunai, Transfer, atau QRIS) lalu ketuk 'Tandai Lunas'.",
            "Transaksi otomatis tercatat di daftar Transaksi dengan label 'Dari tagihan'."
        )
    ),
    HelpTopicItem(
        id = "stop_mulai",
        title = "Cara Berhenti (STOP) atau Mengaktifkan Lagi (MULAI) Pesan WA",
        category = "Bot WhatsApp",
        summary = "Siswa memiliki kendali penuh atas pesan otomatis WhatsApp dari IX-H Hub.",
        steps = listOf(
            "Untuk berhenti menerima pesan otomatis, cukup balas 'STOP' pada chat WhatsApp bot IX-H Hub.",
            "Status nomor siswa otomatis berubah menjadi 'Berhenti' dan dilewati saat pengiriman massal.",
            "Untuk mengaktifkan kembali, balas 'MULAI' di WhatsApp atau minta Admin mengaktifkan dari menu Detail Pengguna."
        )
    ),
    HelpTopicItem(
        id = "absensi",
        title = "Cara Mencatat Absensi Harian & Mengubah Status Siswa",
        category = "Absensi",
        summary = "Semua siswa terdaftar otomatis berstatus Hadir (H) sebagai bawaan agar pencatatan selesai < 30 detik.",
        steps = listOf(
            "Buka tab Absensi lalu ketuk 'Ambil Absensi Hari Ini'.",
            "Semua siswa otomatis bertanda H (Hadir). Anda cukup mengetuk I (Izin), S (Sakit), atau A (Alpha) pada siswa yang tidak hadir.",
            "Ketuk 'Simpan Absensi'. Setiap koreksi absensi akan tercatat di Log Aktivitas."
        )
    ),
    HelpTopicItem(
        id = "bot_qr",
        title = "Cara Menghubungkan Ulang Sesi Bot WhatsApp (QR / Kode Pairing)",
        category = "Admin & Server",
        summary = "Panduan khusus Admin saat sesi WangLinMD terputus atau container Pterodactyl di-restart.",
        steps = listOf(
            "Buka Beranda atau Profil → pilih 'Panel Bot WhatsApp'.",
            "Ketuk 'Tautkan Ulang QR / Kode Pairing'. Pilih metode Kode Pairing 8 karakter.",
            "Buka WhatsApp di HP Bot → Perangkat Tertaut → masukkan kode pairing tersebut."
        ),
        forAdminOnly = true
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(
    activeUser: UserEntity,
    onOpenArticle: (String) -> Unit,
    onStartTourAgain: () -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showContactAdminSheet by remember { mutableStateOf(false) }

    val isAdminUser = activeUser.role == UserRole.ADMIN.name
    val allowedTopics = remember(activeUser.role) {
        HELP_TOPICS.filter { isAdminUser || !it.forAdminOnly }
    }
    val trimmed = query.trim()
    val isLiveSearch = trimmed.length >= 2
    val results = if (isLiveSearch) {
        allowedTopics.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.summary.contains(trimmed, ignoreCase = true) ||
                it.category.contains(trimmed, ignoreCase = true)
        }
    } else {
        allowedTopics
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Pusat Bantuan", onBack = onBack)

        IxhOrganicModuleBanner(
            eyebrowTag = "Panduan Cepat IX-H",
            title = "Pusat Bantuan (FAQ)",
            subtitle = "Ketik kata kunci minimal 2 huruf untuk menyorot topik.",
            iconType = IxhSystemIconType.BERANDA
        )

        IxhStyledTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Ketik min. 2 huruf (contoh: tagihan, stop, kas)...",
            leadingIcon = Icons.Outlined.Search,
            testTag = "help_search_input"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("tagihan", "STOP", "absensi", "QR").forEach { kw ->
                IxhSculptedFilterChip(
                    label = kw,
                    selected = query.equals(kw, ignoreCase = true),
                    onClick = { query = kw }
                )
            }
        }

        if (results.isEmpty()) {
            IxhCard(
                backgroundColor = IxhWhite,
                hasHardShadow = true,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IxhBlobMascot(expression = BlobExpression.SAD_ERROR, size = 64.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Topik \"$trimmed\" tidak ditemukan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = IxhInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Coba kata kunci lain seperti 'tagihan', 'absensi', atau hubungi Admin Kelas IX-H.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IxhTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    IxhPrimaryButton(
                        text = "Hubungi Admin Kelas IX-H",
                        onClick = { showContactAdminSheet = true }
                    )
                }
            }
        } else {
            results.forEach { topic ->
                IxhCard(
                    backgroundColor = IxhWhite,
                    leftStripeColor = if (topic.forAdminOnly) IxhInk else IxhYellow,
                    onClick = { onOpenArticle(topic.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IxhStatusChip(text = topic.category, tone = ChipTone.YELLOW)
                        if (topic.forAdminOnly) {
                            IxhStatusChip(text = "Khusus Admin", tone = ChipTone.NEUTRAL)
                        }
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    HighlightedText(
                        fullText = topic.title,
                        highlight = if (isLiveSearch) trimmed else ""
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = topic.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = IxhTextSecondary
                    )
                }
            }
        }

        IxhSecondaryButton(
            text = "Ulangi Tur Panduan Aplikasi",
            onClick = onStartTourAgain
        )
        IxhSecondaryButton(
            text = "Masih Butuh Bantuan? Hubungi Admin",
            onClick = { showContactAdminSheet = true }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showContactAdminSheet) {
        val design = LocalIxhDesign.current
        ModalBottomSheet(
            onDismissRequest = { showContactAdminSheet = false },
            containerColor = design.resolvedSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Hubungi Admin Kelas IX-H",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk
                )
                Text(
                    text = "Silakan hubungi Admin Kelas IX-H melalui grup resmi kelas atau Ketua Kelas untuk bantuan akun, reset password, dan verifikasi nomor WhatsApp.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = design.resolvedTextSecondary
                )
                IxhPrimaryButton(
                    text = "Tutup",
                    onClick = { showContactAdminSheet = false }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HighlightedText(fullText: String, highlight: String) {
    val design = LocalIxhDesign.current
    if (highlight.isBlank() || !fullText.contains(highlight, ignoreCase = true)) {
        Text(
            text = fullText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = design.resolvedInk
        )
        return
    }
    val annotated = buildAnnotatedString {
        var start = 0
        val lowerFull = fullText.lowercase()
        val lowerQuery = highlight.lowercase()
        while (start < fullText.length) {
            val idx = lowerFull.indexOf(lowerQuery, start)
            if (idx < 0) {
                append(fullText.substring(start))
                break
            }
            if (idx > start) {
                append(fullText.substring(start, idx))
            }
            withStyle(SpanStyle(background = IxhYellow, fontWeight = FontWeight.ExtraBold, color = IxhInk)) {
                append(fullText.substring(idx, idx + highlight.length))
            }
            start = idx + highlight.length
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = design.resolvedInk
    )
}

@Composable
fun HelpArticleDetailScreen(
    topicId: String,
    onHelpfulToast: (String) -> Unit,
    onBack: () -> Unit
) {
    val topic = HELP_TOPICS.firstOrNull { it.id == topicId } ?: HELP_TOPICS.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IxhSubScreenTopBar(title = "Artikel Panduan", onBack = onBack)

        IxhCard(
            backgroundColor = IxhYellow,
            borderColor = IxhInk,
            hasHardShadow = true
        ) {
            IxhStatusChip(text = topic.category, tone = ChipTone.NEUTRAL)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = topic.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = IxhInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = IxhInk.copy(alpha = 0.85f)
            )
        }

        IxhCard(backgroundColor = IxhWhite, hasHardShadow = true) {
            Text(
                text = "LANGKAH DEMI LANGKAH",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = IxhInk
            )
            Spacer(modifier = Modifier.height(10.dp))
            topic.steps.forEachIndexed { idx, stepText ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .neubrutalShadow(enabled = true, cornerRadius = 8.dp, offsetY = 1.8.dp, offsetX = 1.4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(IxhYellow)
                            .border(1.8.dp, IxhInk, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IxhInk
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stepText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IxhInk,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        IxhCard(backgroundColor = IxhWhite) {
            Text(
                text = "Apakah panduan ini membantu?",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = IxhInk
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IxhPrimaryButton(
                    text = "Ya, Membantu",
                    onClick = { onHelpfulToast("Terima kasih atas masukannya!") },
                    modifier = Modifier.weight(1f)
                )
                IxhSecondaryButton(
                    text = "Kurang Jelas",
                    onClick = { onHelpfulToast("Kami akan memperbarui artikel ini.") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// =========================================================================
// STORYBOARD 32, 32A & 32D: TUR PANDUAN COACHMARK
// =========================================================================

@Composable
fun CoachmarkTourOverlay(
    tourState: TourUiState,
    activeUser: UserEntity,
    onStartTour: () -> Unit,
    onNextStep: (Int) -> Unit,
    onPrevStep: () -> Unit,
    onDismissTour: () -> Unit,
    onSwitchTabForStep: (MainNavTab) -> Unit
) {
    val isSiswa = activeUser.role == UserRole.SISWA.name
    val steps = if (isSiswa) {
        listOf(
            Triple("1. Ringkasan Kelas & Pribadi", "Di Beranda, kamu bisa langsung melihat kehadiranmu dan status tagihan kas minggu ini.", MainNavTab.BERANDA),
            Triple("2. Riwayat Kehadiranku", "Tab Absensi menampilkan kalender kehadiranmu bulan ini dan target aman ≥90%.", MainNavTab.ABSENSI),
            Triple("3. Kartu Tagihan Kas Saya", "Tab Kas memudahkanmu mengecek rincian kas Rp6.000 dan mengirim bukti bayar via WhatsApp.", MainNavTab.KAS),
            Triple("4. Jadwal 6 Hari & Pengingat Malam", "Cek jadwal Senin–Sabtu dan nyalakan pengingat pukul 20.00 WIB agar tidak lupa buku.", MainNavTab.JADWAL),
            Triple("5. Tugas & Arti Warna", "Garis merah berarti besok dikumpulkan, kuning 2–3 hari lagi, biru masih lama. Tandai selesai kapan saja!", MainNavTab.TUGAS)
        )
    } else {
        listOf(
            Triple("1. Kartu Ringkasan Beranda", "Pantau kehadiran siswa, kas terkonfirmasi, jadwal hari ini & tugas mendesak dalam satu layar.", MainNavTab.BERANDA),
            Triple("2. Ambil Absensi < 30 Detik", "Semua siswa otomatis Hadir (H). Cukup ketuk I, S, atau A untuk siswa yang berhalangan hadir.", MainNavTab.ABSENSI),
            Triple("3. Tagihan Kas & WhatsApp Otomatis", "Saat siswa ditandai Lunas di tab Tagihan, saldo Kas otomatis bertambah tanpa input ganda.", MainNavTab.KAS),
            Triple("4. Jadwal Senin–Sabtu & Kalender", "Kelola jadwal 6 hari sekolah beserta pengingat persiapan malam pukul 20.00 WIB.", MainNavTab.JADWAL),
            Triple("5. Tugas & Lampiran PDF", "Tambahkan tugas kelas dan pantau indikator warna tenggat waktu.", MainNavTab.TUGAS),
            Triple("6. Panel Bot WA, Backup & Audit Log", "Akses cepat di Beranda untuk memantau sesi WangLinMD, Backup/Restore database, dan Audit Log.", MainNavTab.BERANDA)
        )
    }

    if (tourState.showOfferDialog) {
        val dialogDesign = LocalIxhDesign.current
        AlertDialog(
            onDismissRequest = onDismissTour,
            shape = RoundedCornerShape(28.dp),
            containerColor = dialogDesign.resolvedSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IxhBlobMascot(expression = BlobExpression.SMILE_HAPPY, size = 48.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Kenalan Singkat 30 Detik?",
                        fontWeight = FontWeight.ExtraBold,
                        color = dialogDesign.resolvedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            text = {
                Text(
                    text = "Ikuti tur singkat (${steps.size} langkah) untuk melihat cara kerja IX-H Hub bagi peran ${activeUser.role}.",
                    color = dialogDesign.resolvedTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onStartTour,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Mulai Tur →", color = dialogDesign.resolvedInk, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissTour,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Lewati", color = dialogDesign.resolvedTextSecondary)
                }
            }
        )
    }

    if (tourState.isActive) {
        val currentIdx = (tourState.currentStep - 1).coerceIn(0, steps.lastIndex)
        val (stepTitle, stepDesc, _) = steps[currentIdx]

        val design = LocalIxhDesign.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {}
                .navigationBarsPadding()
                .padding(20.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            IxhCard(
                backgroundColor = design.resolvedYellowSoft,
                borderColor = design.resolvedOutline,
                hasHardShadow = true,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(bottom = 72.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IxhStatusChip(
                        text = "LANGKAH ${tourState.currentStep} DARI ${steps.size} • ${activeUser.role}",
                        tone = ChipTone.OUTLINE_YELLOW,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button, onClick = onDismissTour)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lewati Tur ✕",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = design.resolvedTextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stepTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stepDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = design.resolvedInk
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (tourState.currentStep > 1) {
                        IxhSecondaryButton(
                            text = "← Kembali",
                            onClick = {
                                val prevTab = steps[(currentIdx - 1).coerceAtLeast(0)].third
                                onSwitchTabForStep(prevTab)
                                onPrevStep()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    IxhPrimaryButton(
                        text = if (tourState.currentStep == steps.size) "Selesai Tur ✓" else "Lanjut →",
                        onClick = {
                            if (currentIdx + 1 <= steps.lastIndex) {
                                onSwitchTabForStep(steps[currentIdx + 1].third)
                            }
                            onNextStep(steps.size)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (tourState.showFinishedScreen) {
        val finishedDesign = LocalIxhDesign.current
        AlertDialog(
            onDismissRequest = onDismissTour,
            shape = RoundedCornerShape(28.dp),
            containerColor = finishedDesign.resolvedSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IxhBlobMascot(expression = BlobExpression.SMILE_HAPPY, size = 52.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Kamu Siap Pakai IX-H Hub!",
                        fontWeight = FontWeight.ExtraBold,
                        color = finishedDesign.resolvedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            text = {
                Text(
                    text = "Tur selesai. Kamu bisa mengulangi tur ini kapan saja melalui menu Profil → Pusat Bantuan.",
                    color = finishedDesign.resolvedTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onDismissTour,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Mulai Gunakan Aplikasi", color = finishedDesign.resolvedInk, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}
