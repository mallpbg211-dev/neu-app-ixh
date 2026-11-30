package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AssignmentEntity
import com.example.data.local.ScheduleEntity
import com.example.data.local.TaskDeadlineUtils
import com.example.data.local.TaskUrgencyLevel
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import java.util.TimeZone
import com.example.ui.components.BlobMascotState
import com.example.ui.components.ChipTone
import com.example.ui.components.IxhAlertBanner
import com.example.ui.components.IxhCard
import com.example.ui.components.IxhCircleIcon
import com.example.ui.components.IxhEmptyStateCard
import com.example.ui.components.IxhNeubrutalToggle
import com.example.ui.components.IxhOrganicModuleBanner
import com.example.ui.components.IxhOrganicWaveDivider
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
import com.example.ui.components.IxhTopBrandHeader
import com.example.ui.components.ixhOrganicScreenBackdrop
import com.example.ui.components.neubrutalShadow
import com.example.ui.theme.IxhAmber
import com.example.ui.theme.IxhAmberBg
import com.example.ui.theme.IxhBlue
import com.example.ui.theme.IxhBlueBg
import com.example.ui.theme.IxhBorder
import com.example.ui.theme.IxhCream
import com.example.ui.theme.IxhGreen
import com.example.ui.theme.IxhGreenBg
import com.example.ui.theme.IxhGreenText
import com.example.ui.theme.IxhInk
import com.example.ui.theme.IxhPopCoral
import com.example.ui.theme.IxhPopCoralBg
import com.example.ui.theme.IxhPopLavender
import com.example.ui.theme.IxhPopLavenderBg
import com.example.ui.theme.IxhPopMintBg
import com.example.ui.theme.IxhPopSky
import com.example.ui.theme.IxhPopSkyBg
import com.example.ui.theme.IxhRed
import com.example.ui.theme.IxhRedBg
import com.example.ui.theme.IxhSurfaceMuted
import com.example.ui.theme.IxhTextSecondary
import com.example.ui.theme.IxhWhite
import com.example.ui.theme.IxhYellow
import com.example.ui.theme.IxhYellowLight
import com.example.ui.theme.LocalIxhDesign
import com.example.ui.viewmodel.AppScreenRoute

// =========================================================================
// REDESIGN V2: JADWAL PELAJARAN (VERTICAL TIME-RAIL) & KALENDER AKADEMIK
// =========================================================================

@Composable
fun ScheduleMainTabScreen(
    activeUser: UserEntity,
    schedules: List<ScheduleEntity>,
    selectedDayCode: String,
    unreadNotificationCount: Int,
    onSelectDay: (String) -> Unit,
    onOpenScheduleDetail: (ScheduleEntity) -> Unit,
    onNavigate: (AppScreenRoute) -> Unit,
    onOpenRoleSwitcher: () -> Unit
) {
    val days = listOf(
        "Sen" to "Senin",
        "Sel" to "Selasa",
        "Rab" to "Rabu",
        "Kam" to "Kamis",
        "Jum" to "Jumat",
        "Sab" to "Sabtu"
    )
    val design = LocalIxhDesign.current
    val daySchedules = schedules.filter { it.dayCode == selectedDayCode }
    val selectedDayFullName = days.firstOrNull { it.first == selectedDayCode }?.second ?: selectedDayCode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhTopBrandHeader(
            roleLabel = activeUser.role,
            unreadNotificationCount = unreadNotificationCount,
            onNotificationsClick = { onNavigate(AppScreenRoute.NOTIFICATIONS_CENTER) },
            onProfileClick = { onNavigate(AppScreenRoute.PROFILE_MAIN) },
            onRoleBadgeClick = onOpenRoleSwitcher,
            onSearchClick = { onNavigate(AppScreenRoute.GLOBAL_SEARCH) }
        )

        IxhOrganicModuleBanner(
            eyebrowTag = "KRONOLOGI KELAS IX-H",
            title = "Jadwal Pelajaran",
            subtitle = "Hari $selectedDayFullName • ${daySchedules.count { !it.isBreak }} Mata Pelajaran",
            iconType = IxhSystemIconType.JADWAL,
            trailingContent = {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button) {
                            onNavigate(AppScreenRoute.ACADEMIC_CALENDAR)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    IxhStatusChip(
                        text = "Kalender",
                        tone = ChipTone.OUTLINE_YELLOW
                    )
                }
            }
        )

        // 6-Day Selector Pill Bar (Senin - Sabtu) with active lesson badge count & sculpted shape
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            days.forEach { (code, _) ->
                val isSelected = code == selectedDayCode
                val lessonCountForDay = schedules.count { it.dayCode == code && !it.isBreak }
                val dayShape = RoundedCornerShape(topStart = 13.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 13.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .then(
                            if (isSelected) Modifier.neubrutalShadow(enabled = !design.isGlass, cornerRadius = 12.dp, offsetX = 2.4.dp, offsetY = 3.2.dp, shadowColor = design.resolvedShadowColor)
                            else Modifier
                        )
                        .clip(dayShape)
                        .background(if (isSelected) IxhPopSky else design.resolvedSurface)
                        .border(
                            width = if (isSelected) 2.4.dp else 1.8.dp,
                            color = design.resolvedOutline,
                            shape = dayShape
                        )
                        .clickable(role = Role.Tab) { onSelectDay(code) }
                        .testTag("schedule_day_$code"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(design.resolvedOutline)
                        )
                    }
                    Column(
                        modifier = Modifier.padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = code,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) IxhInk else design.resolvedInk
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$lessonCountForDay mapel",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) IxhInk else design.resolvedTextSecondary
                        )
                    }
                }
            }
        }

        // Night Reminder Banner Card
        IxhCard(
            backgroundColor = IxhPopLavenderBg,
            borderColor = IxhInk,
            leftStripeColor = IxhPopLavender,
            hasHardShadow = true,
            onClick = { onNavigate(AppScreenRoute.SCHEDULE_NIGHT_REMINDER) }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IxhCircleIcon(
                        icon = Icons.Outlined.NotificationsActive,
                        bgColor = IxhPopLavender,
                        hasBorder = true,
                        size = 34.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Pengingat Malam Hari • 20.00 WIB",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = design.resolvedInk
                        )
                        Text(
                            text = "Siapkan buku & perlengkapan esok hari",
                            style = MaterialTheme.typography.bodySmall,
                            color = design.resolvedTextSecondary
                        )
                    }
                }
                Text(
                    text = "Atur →",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk
                )
            }
        }

        IxhOrganicWaveDivider()

        val isSiswa = activeUser.role == UserRole.SISWA.name
        if (daySchedules.isEmpty()) {
            IxhEmptyStateCard(
                title = "Belum ada jadwal yang ditambahkan.",
                subtitle = "Jadwal pelajaran hari $selectedDayFullName belum diisi. ${if (!isSiswa) "Ketuk tombol di bawah untuk menambahkan jadwal pelajaran." else "Pengurus kelas belum menambahkan jadwal hari ini."}",
                mascotState = BlobMascotState.IDLE,
                actionText = if (!isSiswa) "+ Tambah Jadwal" else null,
                onActionClick = if (!isSiswa) ({ onNavigate(AppScreenRoute.SCHEDULE_FORM) }) else null,
                testTag = "schedule_empty_state"
            )
        } else {
            // Dedicated Vertical Time-Rail Layout for Schedule Screen
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                daySchedules.forEachIndexed { idx, item ->
                    val isOngoing = idx == 0 && !item.isBreak
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Left Time & Rail Column
                        Column(
                            modifier = Modifier
                                .width(66.dp)
                                .fillMaxHeight()
                                .padding(top = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isOngoing) IxhInk else design.resolvedYellowSoft)
                                    .border(1.8.dp, design.resolvedOutline, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.startTime,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isOngoing) IxhYellow else design.resolvedInk
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.endTime,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = design.resolvedTextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            item.isBreak -> design.resolvedSurfaceMuted
                                            isOngoing -> IxhYellow
                                            else -> IxhBlue
                                        }
                                    )
                                    .border(2.2.dp, design.resolvedOutline, CircleShape)
                            )
                            if (idx < daySchedules.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .weight(1f)
                                        .background(design.resolvedOutline)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Right Schedule Content Card
                        Box(modifier = Modifier.weight(1f)) {
                            if (item.isBreak) {
                                IxhCard(
                                    backgroundColor = IxhSurfaceMuted,
                                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "ISTIRAHAT • ${item.subject}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = design.resolvedTextSecondary
                                        )
                                        IxhStatusChip(text = "${item.startTime}–${item.endTime}", tone = ChipTone.NEUTRAL)
                                    }
                                }
                            } else {
                                IxhCard(
                                    backgroundColor = if (isOngoing) IxhYellowLight else IxhWhite,
                                    borderColor = if (isOngoing) IxhInk else null,
                                    hasHardShadow = isOngoing,
                                    leftStripeColor = if (isOngoing) IxhYellow else IxhBlue,
                                    onClick = { onOpenScheduleDetail(item) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IxhStatusChip(
                                            text = if (isOngoing) "Jam Pertama" else item.room,
                                            tone = if (isOngoing) ChipTone.OUTLINE_YELLOW else ChipTone.NEUTRAL
                                        )
                                        Text(
                                            text = "Detail →",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = design.resolvedInk
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.subject,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = design.resolvedInk
                                    )
                                    Text(
                                        text = "${item.teacher} • ${item.room}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = design.resolvedTextSecondary
                                    )
                                    if (item.notes.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Catatan: ${item.notes}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = IxhInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isSiswa) {
                IxhSecondaryButton(
                    text = "+ Tambah Jadwal Pelajaran",
                    onClick = { onNavigate(AppScreenRoute.SCHEDULE_FORM) },
                    testTag = "schedule_add_button"
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun ScheduleFormScreen(
    defaultDayCode: String,
    onSave: (dayCode: String, startTime: String, endTime: String, subject: String, teacher: String, room: String, notes: String, isBreak: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val design = LocalIxhDesign.current
    val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
    var selectedDay by remember { mutableStateOf(defaultDayCode.ifBlank { "Sen" }) }
    var startTime by remember { mutableStateOf("07.00") }
    var endTime by remember { mutableStateOf("08.20") }
    var subject by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("Ruang IX-H") }
    var notes by remember { mutableStateOf("") }
    var isBreak by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Tambah Jadwal Pelajaran", onBack = onBack)

        IxhOrganicModuleBanner(
            eyebrowTag = "PENJADWALAN IX-H",
            title = "Atur Slot Mata Pelajaran",
            subtitle = "Jadwal tersimpan lokal & siap diakses mode offline",
            iconType = IxhSystemIconType.JADWAL
        )

        IxhSculptedSectionHeader(title = "Pilih Hari Sekolah")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            days.forEach { d ->
                IxhSculptedFilterChip(
                    label = d,
                    selected = selectedDay == d,
                    onClick = { selectedDay = d }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IxhStyledTextField(
                value = startTime,
                onValueChange = { startTime = it },
                label = "Jam Mulai",
                modifier = Modifier.weight(1f)
            )
            IxhStyledTextField(
                value = endTime,
                onValueChange = { endTime = it },
                label = "Jam Selesai",
                modifier = Modifier.weight(1f)
            )
        }

        IxhStyledTextField(
            value = subject,
            onValueChange = {
                subject = it
                errorMsg = null
            },
            label = "Mata Pelajaran",
            placeholder = "Contoh: Matematika",
            testTag = "schedule_subject_input"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IxhStyledTextField(
                value = teacher,
                onValueChange = { teacher = it },
                label = "Nama Guru",
                modifier = Modifier.weight(1f)
            )
            IxhStyledTextField(
                value = room,
                onValueChange = { room = it },
                label = "Ruangan",
                modifier = Modifier.weight(1f)
            )
        }

        IxhStyledTextField(
            value = notes,
            onValueChange = { notes = it },
            label = "Catatan Perlengkapan (Opsional)"
        )

        IxhCard(backgroundColor = IxhWhite) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tandai sebagai Jam Istirahat", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = design.resolvedInk)
                IxhNeubrutalToggle(checked = isBreak, onCheckedChange = { isBreak = it })
            }
        }

        if (errorMsg != null) {
            IxhAlertBanner(text = errorMsg!!, tone = ChipTone.RED)
        }

        IxhPrimaryButton(
            text = "Simpan Jadwal",
            onClick = {
                val cleanSubj = subject.trim()
                if (!isBreak && cleanSubj.isBlank()) {
                    errorMsg = "Nama mata pelajaran wajib diisi (atau aktifkan Jam Istirahat)."
                    return@IxhPrimaryButton
                }
                val finalSubject = cleanSubj.ifBlank { "Istirahat" }
                onSave(selectedDay, startTime.trim(), endTime.trim(), finalSubject, teacher.trim().ifBlank { "-" }, room.trim().ifBlank { "Ruang IX-H" }, notes.trim(), isBreak)
            },
            testTag = "save_schedule_button"
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ScheduleDetailScreen(
    schedule: ScheduleEntity?,
    onOpenNightReminder: () -> Unit,
    onToggleReminder: (ScheduleEntity, Boolean) -> Unit = { _, _ -> },
    onDeleteSchedule: ((Int) -> Unit)? = null,
    onBack: () -> Unit
) {
    val design = LocalIxhDesign.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Detail Pelajaran", onBack = onBack)

        if (schedule == null) {
            IxhEmptyStateCard(
                title = "Jadwal tidak ditemukan.",
                subtitle = "Pilih jadwal pelajaran dari daftar untuk melihat rincian guru, ruangan, dan catatan perlengkapan.",
                mascotState = BlobMascotState.IDLE
            )
        } else {
            var reminderOn by remember(schedule.id, schedule.reminderEnabled) { mutableStateOf(schedule.reminderEnabled) }

            IxhCard(
                backgroundColor = IxhYellow,
                hasHardShadow = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                IxhStatusChip(text = "Hari ${schedule.dayCode} • ${schedule.startTime}–${schedule.endTime}", tone = ChipTone.NEUTRAL)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = schedule.subject,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
                Text(
                    text = "${schedule.teacher} • ${schedule.room}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IxhInk
                )
            }

            IxhCard(backgroundColor = IxhWhite) {
                Text(
                    text = "CATATAN & PERLENGKAPAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = design.resolvedTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = schedule.notes.ifBlank { "Siapkan buku paket dan buku catatan pelajaran ${schedule.subject}." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = design.resolvedInk
                )
            }

            IxhCard(backgroundColor = IxhWhite) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ingatkan Malam Sebelumnya",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = design.resolvedInk
                        )
                        Text(
                            text = "Notifikasi pukul ${schedule.reminderTime}",
                            style = MaterialTheme.typography.bodySmall,
                            color = design.resolvedTextSecondary
                        )
                    }
                    IxhNeubrutalToggle(
                        checked = reminderOn,
                        onCheckedChange = {
                            reminderOn = it
                            onToggleReminder(schedule, it)
                        }
                    )
                }
            }

            IxhSecondaryButton(
                text = "Atur Jam Pengingat Malam (${schedule.reminderTime})",
                onClick = onOpenNightReminder
            )

            if (onDeleteSchedule != null) {
                IxhSecondaryButton(
                    text = "Hapus Slot Jadwal",
                    icon = Icons.Outlined.DeleteOutline,
                    isDanger = true,
                    onClick = { showDeleteConfirm = true }
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDeleteConfirm && schedule != null && onDeleteSchedule != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = design.resolvedSurface,
            title = { Text("Hapus Jadwal?", fontWeight = FontWeight.ExtraBold, color = design.resolvedInk) },
            text = { Text("Slot pelajaran '${schedule.subject}' (${schedule.dayCode}) akan dihapus dari jadwal kelas.", color = design.resolvedInk) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteSchedule(schedule.id)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Ya, Hapus", color = design.resolvedErrorText, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = design.resolvedInk)
                }
            }
        )
    }
}

@Composable
fun ScheduleNightReminderScreen(
    defaultTimeWib: String,
    defaultEnabled: Boolean = true,
    onSave: (Boolean, String) -> Unit,
    onBack: () -> Unit
) {
    val design = LocalIxhDesign.current
    var enabled by remember(defaultEnabled) { mutableStateOf(defaultEnabled) }
    var selectedTime by remember(defaultTimeWib) { mutableStateOf(defaultTimeWib) }
    val timeOptions = listOf("19.00 WIB", "19.30 WIB", "20.00 WIB", "20.30 WIB")
    val requestPermissionAndSave = rememberNotificationPermissionRequester {
        onSave(enabled, selectedTime)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Pengingat Persiapan", onBack = onBack)

        IxhCard(backgroundColor = IxhWhite, hasHardShadow = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aktifkan Pengingat Malam",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedInk
                    )
                    Text(
                        text = "Kirim pengingat jadwal esok hari setiap malam (Minggu–Jumat)",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                }
                IxhNeubrutalToggle(checked = enabled, onCheckedChange = { enabled = it })
            }
        }

        IxhSculptedSectionHeader(title = "Pilih Jam Pengingat")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            timeOptions.forEach { t ->
                IxhSculptedFilterChip(
                    label = t.removeSuffix(" WIB"),
                    selected = selectedTime == t,
                    onClick = { selectedTime = t },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        IxhReminderReliabilityCard()

        IxhOrganicWaveDivider()

        Text(
            text = "CONTOH NOTIFIKASI MALAM INI",
            style = MaterialTheme.typography.labelSmall,
            color = design.resolvedTextSecondary
        )
        IxhCard(
            backgroundColor = IxhYellowLight,
            borderColor = IxhInk
        ) {
            Text(
                text = "IX-H Hub • $selectedTime",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = design.resolvedInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pengingat otomatis: Periksa daftar mata pelajaran dan perlengkapan kelas IX-H untuk esok hari.",
                style = MaterialTheme.typography.bodySmall,
                color = design.resolvedInk
            )
        }

        IxhPrimaryButton(
            text = "Simpan Pengingat",
            onClick = {
                if (enabled) requestPermissionAndSave() else onSave(false, selectedTime)
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun AcademicCalendarScreen(
    schedules: List<ScheduleEntity> = emptyList(),
    assignments: List<AssignmentEntity> = emptyList(),
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Kalender Akademik", onBack = onBack)

        IxhCard(backgroundColor = IxhWhite, hasHardShadow = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kalender Kelas IX-H",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
                IxhStatusChip(text = "${schedules.size} Jadwal • ${assignments.size} Tugas", tone = ChipTone.YELLOW)
            }
            Spacer(modifier = Modifier.height(10.dp))
            val dayHeaders = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                dayHeaders.forEach { d ->
                    Text(
                        text = d,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (d == "Min") IxhRed else IxhTextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            val rows = listOf(
                listOf(1, 2, 3, 4, 5, 6, 7),
                listOf(8, 9, 10, 11, 12, 13, 14),
                listOf(15, 16, 17, 18, 19, 20, 21),
                listOf(22, 23, 24, 25, 26, 27, 28)
            )
            rows.forEach { week ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    week.forEach { dayNum ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (dayNum == 1) IxhYellow else Color.Transparent)
                                .then(
                                    if (dayNum == 1) Modifier.border(2.dp, IxhInk, CircleShape)
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayNum.toString(),
                                fontSize = 11.sp,
                                fontWeight = if (dayNum == 1) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = IxhInk
                            )
                        }
                    }
                }
            }
        }

        IxhOrganicWaveDivider()
        IxhSculptedSectionHeader(title = "Agenda & Tenggat Tugas Aktif")

        if (assignments.isEmpty() && schedules.isEmpty()) {
            IxhEmptyStateCard(
                title = "Belum ada kegiatan atau tenggat tugas.",
                subtitle = "Tambahkan jadwal pelajaran atau tugas sekolah agar otomatis tampil di kalender akademik kelas IX-H.",
                mascotState = BlobMascotState.IDLE
            )
        } else {
            val calDesign = LocalIxhDesign.current
            assignments.forEach { task ->
                val eval = TaskDeadlineUtils.evaluateAssignment(task)
                val chipTone = when (eval.urgency) {
                    TaskUrgencyLevel.SELESAI -> ChipTone.GREEN
                    TaskUrgencyLevel.MENDESAK -> ChipTone.RED
                    TaskUrgencyLevel.SEDANG -> ChipTone.YELLOW
                    TaskUrgencyLevel.NORMAL -> ChipTone.BLUE
                }
                IxhCard(backgroundColor = IxhWhite) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${task.subject} — ${task.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = calDesign.resolvedInk
                            )
                            Text(
                                text = "Tenggat: ${task.deadlineLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = calDesign.resolvedTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IxhStatusChip(
                            text = eval.chipLabel,
                            tone = chipTone
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// REDESIGN V2: TUGAS SEKOLAH + PROGRESS TRACKER + INFO SHEET ARTI WARNA
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksMainTabScreen(
    activeUser: UserEntity,
    assignments: List<AssignmentEntity>,
    unreadNotificationCount: Int,
    onOpenAssignmentDetail: (AssignmentEntity) -> Unit,
    onToggleComplete: (AssignmentEntity) -> Unit,
    onNavigate: (AppScreenRoute) -> Unit,
    onOpenRoleSwitcher: () -> Unit
) {
    val isSiswa = activeUser.role == UserRole.SISWA.name
    var filterTab by remember { mutableIntStateOf(0) } // 0=Semua, 1=Belum Selesai, 2=Selesai
    var showColorInfoSheet by remember { mutableStateOf(false) }

    val totalTasks = assignments.size
    val completedTasks = assignments.count { it.isCompleted }
    val upcomingTasks = (totalTasks - completedTasks).coerceAtLeast(0)
    val urgentTasks = assignments.count {
        !it.isCompleted && TaskDeadlineUtils.evaluateAssignment(it).urgency == TaskUrgencyLevel.MENDESAK
    }
    val progressPct = if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0

    val filtered = assignments.filter {
        when (filterTab) {
            1 -> !it.isCompleted
            2 -> it.isCompleted
            else -> true
        }
    }

    Box(modifier = Modifier.fillMaxSize().ixhOrganicScreenBackdrop()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IxhTopBrandHeader(
                roleLabel = activeUser.role,
                unreadNotificationCount = unreadNotificationCount,
                onNotificationsClick = { onNavigate(AppScreenRoute.NOTIFICATIONS_CENTER) },
                onProfileClick = { onNavigate(AppScreenRoute.PROFILE_MAIN) },
                onRoleBadgeClick = onOpenRoleSwitcher,
                onSearchClick = { onNavigate(AppScreenRoute.GLOBAL_SEARCH) }
            )

            IxhOrganicModuleBanner(
                eyebrowTag = "PAPAN PRIORITAS TUGAS",
                title = "Tugas Kelas IX-H",
                subtitle = "Progres penyelesaian $progressPct% • $urgentTasks mendesak",
                iconType = IxhSystemIconType.TUGAS,
                trailingContent = {
                    val taskBannerDesign = LocalIxhDesign.current
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .neubrutalShadow(
                                enabled = !taskBannerDesign.isGlass,
                                cornerRadius = 12.dp,
                                offsetX = 2.dp,
                                offsetY = 2.6.dp,
                                shadowColor = taskBannerDesign.resolvedShadowColor
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .background(taskBannerDesign.resolvedSurface)
                            .border(2.2.dp, taskBannerDesign.resolvedOutline, RoundedCornerShape(12.dp))
                            .clickable { showColorInfoSheet = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("task_color_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Arti Warna Tugas",
                            tint = taskBannerDesign.resolvedInk,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Arti Warna",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = taskBannerDesign.resolvedInk
                        )
                    }
                }
            )

            // Summary KPI Row + Completion Bar
            val taskKpiDesign = LocalIxhDesign.current
            IxhCard(
                backgroundColor = IxhWhite,
                hasHardShadow = true,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskKpiMiniCard("Total", totalTasks.toString(), taskKpiDesign.resolvedPopSkyBg, Modifier.weight(1f))
                    TaskKpiMiniCard("Selesai", completedTasks.toString(), taskKpiDesign.resolvedPopMintBg, Modifier.weight(1f))
                    TaskKpiMiniCard("Mendatang", upcomingTasks.toString(), taskKpiDesign.resolvedPopCoralBg, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(11.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(IxhSurfaceMuted)
                        .border(1.8.dp, IxhInk, RoundedCornerShape(999.dp))
                ) {
                    if (completedTasks > 0 && totalTasks > 0) {
                        Box(
                            modifier = Modifier
                                .weight(completedTasks.toFloat())
                                .height(11.dp)
                                .background(IxhGreen)
                        )
                    }
                    if (upcomingTasks > 0 && totalTasks > 0) {
                        Box(
                            modifier = Modifier
                                .weight(upcomingTasks.toFloat())
                                .height(11.dp)
                                .background(IxhYellow)
                        )
                    }
                }
            }

            IxhOrganicWaveDivider()
            IxhSegmentedTabs(
                tabs = listOf("Semua ($totalTasks)", "Belum ($upcomingTasks)", "Selesai ($completedTasks)"),
                selectedIndex = filterTab,
                onTabSelected = { filterTab = it },
                activeColor = IxhPopCoral
            )

            if (filtered.isEmpty()) {
                IxhEmptyStateCard(
                    title = "Belum ada tugas.",
                    subtitle = "Belum ada tugas kelas IX-H pada kategori ini. ${if (!isSiswa) "Ketuk tombol + untuk menambahkan tugas baru." else "Semua tugas telah selesai atau belum ditambahkan."}",
                    mascotState = BlobMascotState.SMILE,
                    actionText = if (!isSiswa) "+ Tambah Tugas" else null,
                    onActionClick = if (!isSiswa) ({ onNavigate(AppScreenRoute.ASSIGNMENT_FORM) }) else null,
                    testTag = "tasks_empty_state"
                )
            } else {
                filtered.forEach { task ->
                    val eval = TaskDeadlineUtils.evaluateAssignment(task)
                    val stripeColor = when (eval.urgency) {
                        TaskUrgencyLevel.SELESAI -> IxhGreen
                        TaskUrgencyLevel.MENDESAK -> IxhRed
                        TaskUrgencyLevel.SEDANG -> IxhAmber
                        TaskUrgencyLevel.NORMAL -> IxhBlue
                    }
                    val (badgeLabel, badgeTone) = when (eval.urgency) {
                        TaskUrgencyLevel.SELESAI -> "Selesai ✓" to ChipTone.GREEN
                        TaskUrgencyLevel.MENDESAK -> {
                            val label = when {
                                eval.isOverdue -> "Terlewat"
                                eval.isDueToday -> "Hari ini"
                                else -> "Mendesak (1 hari)"
                            }
                            label to ChipTone.RED
                        }
                        TaskUrgencyLevel.SEDANG -> eval.chipLabel to ChipTone.YELLOW
                        TaskUrgencyLevel.NORMAL -> eval.chipLabel to ChipTone.BLUE
                    }

                    IxhCard(
                        backgroundColor = IxhWhite,
                        leftStripeColor = stripeColor,
                        onClick = { onOpenAssignmentDetail(task) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${task.subject} • ${task.teacher}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = LocalIxhDesign.current.resolvedTextSecondary,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IxhStatusChip(text = badgeLabel, tone = badgeTone)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LocalIxhDesign.current.resolvedInk,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tenggat: ${task.deadlineLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalIxhDesign.current.resolvedTextSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(role = Role.Button) { onToggleComplete(task) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (task.isCompleted) "Buka Kembali" else "✓ Tandai Selesai",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (task.isCompleted) LocalIxhDesign.current.resolvedTextSecondary else LocalIxhDesign.current.resolvedSuccessText
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        if (!isSiswa) {
            IxhSculptedFab(
                icon = Icons.Outlined.Add,
                contentDescription = "Tambah Tugas",
                testTag = "tasks_fab_add",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp),
                onClick = { onNavigate(AppScreenRoute.ASSIGNMENT_FORM) }
            )
        }
    }

    if (showColorInfoSheet) {
        val design = LocalIxhDesign.current
        ModalBottomSheet(
            onDismissRequest = { showColorInfoSheet = false },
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
                    text = "Arti Warna Garis Tugas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk
                )
                ColorLegendRow(IxhRed, "Merah (Mendesak)", "Tenggat ≤ 1 hari (besok atau hari ini)")
                ColorLegendRow(IxhAmber, "Kuning (Dekat)", "Tenggat 2–3 hari lagi")
                ColorLegendRow(IxhBlue, "Biru (Aman)", "Tenggat ≥ 4 hari lagi")
                ColorLegendRow(IxhGreen, "Hijau (Selesai)", "Tugas sudah ditandai selesai")
                Spacer(modifier = Modifier.height(8.dp))
                IxhPrimaryButton(text = "Mengerti", onClick = { showColorInfoSheet = false })
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TaskKpiMiniCard(label: String, value: String, bg: Color, modifier: Modifier = Modifier) {
    val design = LocalIxhDesign.current
    val kpiShape = RoundedCornerShape(topStart = 13.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 13.dp)
    Column(
        modifier = modifier
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 12.dp,
                offsetX = 2.dp,
                offsetY = 2.8.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(kpiShape)
            .background(bg)
            .border(2.2.dp, design.resolvedOutline, kpiShape)
            .padding(vertical = 8.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = design.resolvedInk
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = design.resolvedInk
        )
    }
}

@Composable
private fun ColorLegendRow(color: Color, title: String, desc: String) {
    val design = LocalIxhDesign.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(8.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = design.resolvedInk
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = design.resolvedTextSecondary
            )
        }
    }
}

@Composable
fun TaskDetailScreen(
    assignment: AssignmentEntity?,
    onToggleComplete: (AssignmentEntity) -> Unit,
    onDownloadToast: (String) -> Unit,
    onBack: () -> Unit,
    canManage: Boolean = false,
    onEdit: (() -> Unit)? = null,
    onDelete: ((Int) -> Unit)? = null
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val detailDesign = LocalIxhDesign.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Detail Tugas", onBack = onBack)

        if (assignment == null) {
            IxhEmptyStateCard(
                title = "Tugas tidak ditemukan.",
                subtitle = "Pilih salah satu tugas pada daftar untuk melihat deskripsi lengkap dan status pengumpulan.",
                mascotState = BlobMascotState.IDLE
            )
        } else {
            val eval = TaskDeadlineUtils.evaluateAssignment(assignment)
            val detailTone = when (eval.urgency) {
                TaskUrgencyLevel.SELESAI -> ChipTone.GREEN
                TaskUrgencyLevel.MENDESAK -> ChipTone.RED
                TaskUrgencyLevel.SEDANG -> ChipTone.YELLOW
                TaskUrgencyLevel.NORMAL -> ChipTone.BLUE
            }
            IxhCard(
                backgroundColor = if (assignment.isCompleted) IxhGreenBg else IxhYellowLight,
                borderColor = IxhInk,
                hasHardShadow = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IxhStatusChip(
                        text = assignment.subject,
                        tone = ChipTone.OUTLINE_YELLOW,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IxhStatusChip(
                        text = eval.chipLabel,
                        tone = detailTone
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = assignment.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = detailDesign.resolvedInk
                )
                Text(
                    text = "Guru: ${assignment.teacher} • Batas: ${assignment.deadlineLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = detailDesign.resolvedTextSecondary
                )
            }

            IxhCard(backgroundColor = IxhWhite) {
                Text(
                    text = "DESKRIPSI & INSTRUKSI TUGAS",
                    style = MaterialTheme.typography.labelSmall,
                    color = detailDesign.resolvedTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = assignment.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = detailDesign.resolvedInk
                )
            }

            if (assignment.attachmentName.isNotBlank()) {
                IxhCard(
                    backgroundColor = IxhWhite,
                    onClick = { onDownloadToast("Mengunduh ${assignment.attachmentName} (${assignment.attachmentSize})...") }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IxhCircleIcon(
                                icon = Icons.Outlined.PictureAsPdf,
                                bgColor = IxhRedBg,
                                iconTint = IxhRed,
                                size = 36.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = assignment.attachmentName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = detailDesign.resolvedInk
                                )
                                Text(
                                    text = "Lampiran PDF • ${assignment.attachmentSize}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = detailDesign.resolvedTextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = "Unduh PDF",
                            tint = detailDesign.resolvedInk
                        )
                    }
                }
            }

            IxhPrimaryButton(
                text = if (assignment.isCompleted) "Buka Kembali Status Tugas" else "✓ Tandai Selesai",
                onClick = { onToggleComplete(assignment) }
            )

            if (canManage && (onEdit != null || onDelete != null)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onEdit != null) {
                        IxhSecondaryButton(
                            text = "Edit Tugas",
                            onClick = onEdit,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (onDelete != null) {
                        IxhSecondaryButton(
                            text = "Hapus Tugas",
                            icon = Icons.Outlined.DeleteOutline,
                            isDanger = true,
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDeleteConfirm && assignment != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = detailDesign.resolvedSurface,
            title = {
                Text("Hapus Tugas?", fontWeight = FontWeight.ExtraBold, color = detailDesign.resolvedInk)
            },
            text = {
                Text(
                    "Tugas '${assignment.title}' dan pengingat H-1 terkait akan dihapus.",
                    color = detailDesign.resolvedTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(assignment.id)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Ya, Hapus", color = detailDesign.resolvedErrorText, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = detailDesign.resolvedInk)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormScreen(
    onSave: (title: String, subject: String, teacher: String, deadlineLabel: String, daysRemaining: Int, description: String, reminderEnabled: Boolean) -> Unit,
    onBack: () -> Unit,
    existingAssignment: AssignmentEntity? = null
) {
    val design = LocalIxhDesign.current
    val taskTimeZone = remember { TimeZone.getDefault() }

    val initialDueParts = remember(existingAssignment?.id, existingAssignment?.deadlineLabel) {
        val parsed = existingAssignment?.deadlineLabel?.let {
            TaskDeadlineUtils.parseDeadlineMillis(it, fallbackTimeZone = taskTimeZone)
        }
        if (parsed != null) {
            val cal = java.util.Calendar.getInstance(taskTimeZone).apply { timeInMillis = parsed }
            Triple(
                TaskDeadlineUtils.toUtcPickerMillis(
                    cal.get(java.util.Calendar.YEAR),
                    cal.get(java.util.Calendar.MONTH),
                    cal.get(java.util.Calendar.DAY_OF_MONTH)
                ),
                cal.get(java.util.Calendar.HOUR_OF_DAY),
                cal.get(java.util.Calendar.MINUTE)
            )
        } else {
            Triple(
                TaskDeadlineUtils.defaultDeadlineUtcPickerMillis(timeZone = taskTimeZone, daysAhead = 1),
                23,
                59
            )
        }
    }

    var title by remember(existingAssignment?.id) { mutableStateOf(existingAssignment?.title ?: "") }
    var subject by remember(existingAssignment?.id) { mutableStateOf(existingAssignment?.subject ?: "") }
    var teacher by remember(existingAssignment?.id) { mutableStateOf(existingAssignment?.teacher ?: "") }
    var selectedDateUtcMillis by remember(existingAssignment?.id) { mutableStateOf(initialDueParts.first) }
    var selectedHour by remember(existingAssignment?.id) { mutableIntStateOf(initialDueParts.second) }
    var selectedMinute by remember(existingAssignment?.id) { mutableIntStateOf(initialDueParts.third) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var description by remember(existingAssignment?.id) { mutableStateOf(existingAssignment?.description ?: "") }
    var reminderOn by remember(existingAssignment?.id) { mutableStateOf(existingAssignment?.reminderEnabled ?: true) }
    var taskErrorMsg by remember { mutableStateOf<String?>(null) }

    val pickedDateParts = remember(selectedDateUtcMillis) {
        TaskDeadlineUtils.extractDatePartsFromUtcPickerMillis(selectedDateUtcMillis)
    }
    val deadlineEpochMillis = remember(pickedDateParts, selectedHour, selectedMinute, taskTimeZone) {
        TaskDeadlineUtils.buildDeadlineEpochMillis(
            year = pickedDateParts.year,
            monthZeroBased = pickedDateParts.month,
            dayOfMonth = pickedDateParts.dayOfMonth,
            hour24 = selectedHour,
            minute = selectedMinute,
            timeZone = taskTimeZone
        )
    }
    val formattedDateDisplay = remember(pickedDateParts, taskTimeZone) {
        TaskDeadlineUtils.formatDateDisplay(
            year = pickedDateParts.year,
            monthZeroBased = pickedDateParts.month,
            dayOfMonth = pickedDateParts.dayOfMonth,
            timeZone = taskTimeZone
        )
    }
    val formattedTimeDisplay = remember(selectedHour, selectedMinute, taskTimeZone) {
        TaskDeadlineUtils.formatTimeDisplay(selectedHour, selectedMinute, taskTimeZone)
    }
    val deadlineLabel = remember(deadlineEpochMillis, taskTimeZone) {
        TaskDeadlineUtils.formatDeadlineLabel(deadlineEpochMillis, taskTimeZone)
    }
    val urgencyEvaluation = remember(deadlineEpochMillis, taskTimeZone) {
        TaskDeadlineUtils.evaluateDeadline(
            deadlineEpochMillis = deadlineEpochMillis,
            isCompleted = false,
            nowMillis = System.currentTimeMillis(),
            timeZone = taskTimeZone
        )
    }
    val executeTaskSave: () -> Unit = {
        val saveTimeEval = TaskDeadlineUtils.evaluateDeadline(
            deadlineEpochMillis = deadlineEpochMillis,
            isCompleted = false,
            nowMillis = System.currentTimeMillis(),
            timeZone = taskTimeZone
        )
        val saveDeadlineLabel = TaskDeadlineUtils.formatDeadlineLabel(deadlineEpochMillis, taskTimeZone)
        val finalSubj = subject.trim()
        val finalTeacher = teacher.trim().ifBlank { "Guru Mapel" }
        val finalTitle = title.trim()
        val finalDesc = description.trim().ifBlank { "Kerjakan tepat waktu dan kumpulkan sesuai instruksi guru." }
        onSave(
            finalTitle,
            finalSubj,
            finalTeacher,
            saveDeadlineLabel,
            saveTimeEval.effectiveDaysRemaining,
            finalDesc,
            reminderOn
        )
    }
    val requestNotifThenSave = rememberNotificationPermissionRequester(onResolved = executeTaskSave)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(
            title = if (existingAssignment != null) "Edit Tugas Kelas" else "Tambah Tugas Baru",
            onBack = onBack
        )

        IxhOrganicModuleBanner(
            eyebrowTag = "PENUGASAN KELAS IX-H",
            title = if (existingAssignment != null) "Perbarui Tugas" else "Buat Tugas Sekolah",
            subtitle = "Lengkapi detail tugas & prioritas tenggat otomatis",
            iconType = IxhSystemIconType.TUGAS
        )

        IxhStyledTextField(
            value = title,
            onValueChange = { title = it },
            label = "Judul Tugas",
            placeholder = "Contoh: Latihan Bab 4 — Fungsi Kuadrat",
            testTag = "task_title_input"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IxhStyledTextField(
                value = subject,
                onValueChange = { subject = it },
                label = "Mata Pelajaran",
                placeholder = "Matematika",
                modifier = Modifier.weight(1f)
            )
            IxhStyledTextField(
                value = teacher,
                onValueChange = { teacher = it },
                label = "Guru",
                placeholder = "Nama Guru",
                modifier = Modifier.weight(1f)
            )
        }

        IxhSculptedSectionHeader(title = "Tenggat Waktu (Otomatis)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeadlinePickerReadOnlyField(
                label = "Tanggal Tenggat",
                valueText = formattedDateDisplay,
                icon = Icons.Outlined.CalendarMonth,
                iconDescription = "Pilih tanggal tenggat",
                onClick = { showDatePicker = true },
                testTag = "task_deadline_date_field",
                modifier = Modifier.weight(1.35f)
            )
            DeadlinePickerReadOnlyField(
                label = "Jam",
                valueText = formattedTimeDisplay,
                icon = Icons.Outlined.AccessTime,
                iconDescription = "Pilih waktu tenggat",
                onClick = { showTimePicker = true },
                testTag = "task_deadline_time_field",
                modifier = Modifier.weight(1f)
            )
        }

        val (urgencyBg, urgencyStripe, urgencyTone) = when (urgencyEvaluation.urgency) {
            TaskUrgencyLevel.MENDESAK -> Triple(IxhRedBg, IxhRed, ChipTone.RED)
            TaskUrgencyLevel.SEDANG -> Triple(IxhAmberBg, IxhAmber, ChipTone.YELLOW)
            else -> Triple(IxhBlueBg, IxhBlue, ChipTone.BLUE)
        }
        IxhCard(
            backgroundColor = urgencyBg,
            leftStripeColor = urgencyStripe,
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TINGKAT URGENSI OTOMATIS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedTextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = urgencyEvaluation.urgency.ruleLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedInk
                    )
                    Text(
                        text = when {
                            urgencyEvaluation.isOverdue -> "Sudah melewati tenggat — otomatis masuk prioritas Mendesak."
                            urgencyEvaluation.isDueToday -> "Jatuh tempo hari ini — prioritas Mendesak."
                            else -> "Tenggat tersimpan: $deadlineLabel"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IxhStatusChip(
                    text = urgencyEvaluation.chipLabel,
                    tone = urgencyTone
                )
            }
        }

        IxhStyledTextField(
            value = description,
            onValueChange = { description = it },
            label = "Deskripsi & Instruksi",
            singleLine = false,
            minLines = 3
        )

        IxhCard(backgroundColor = IxhWhite) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kirim Pengingat H-1",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedInk
                    )
                    Text(
                        text = "Ingatkan semua siswa sehari sebelum tenggat",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary
                    )
                }
                IxhNeubrutalToggle(checked = reminderOn, onCheckedChange = { reminderOn = it })
            }
        }

        taskErrorMsg?.let {
            IxhAlertBanner(
                text = it,
                tone = ChipTone.RED
            )
        }
        IxhPrimaryButton(
            text = if (existingAssignment != null) "Perbarui Tugas" else "Simpan Tugas",
            onClick = {
                if (subject.isBlank() || title.isBlank()) {
                    taskErrorMsg = "Mata pelajaran dan judul tugas wajib diisi."
                } else {
                    taskErrorMsg = null
                    if (reminderOn && !urgencyEvaluation.isOverdue) {
                        requestNotifThenSave()
                    } else {
                        executeTaskSave()
                    }
                }
            },
            testTag = "save_task_button"
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDatePicker) {
        key(selectedDateUtcMillis) {
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateUtcMillis)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                shape = RoundedCornerShape(28.dp),
                colors = DatePickerDefaults.colors(containerColor = design.resolvedSurface),
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { selectedDateUtcMillis = it }
                            showDatePicker = false
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Pilih", fontWeight = FontWeight.ExtraBold, color = design.resolvedInk)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDatePicker = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Batal", color = design.resolvedTextSecondary)
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    colors = DatePickerDefaults.colors(containerColor = design.resolvedSurface)
                )
            }
        }
    }

    if (showTimePicker) {
        key(selectedHour, selectedMinute) {
            val timePickerState = rememberTimePickerState(
                initialHour = selectedHour,
                initialMinute = selectedMinute,
                is24Hour = true
            )
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                shape = RoundedCornerShape(28.dp),
                containerColor = design.resolvedSurface,
                title = {
                    Text(
                        text = "Pilih Waktu Tenggat",
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedInk
                    )
                },
                text = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        TimePicker(state = timePickerState)
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            selectedHour = timePickerState.hour
                            selectedMinute = timePickerState.minute
                            showTimePicker = false
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Pilih", fontWeight = FontWeight.ExtraBold, color = design.resolvedInk)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showTimePicker = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Batal", color = design.resolvedTextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun DeadlinePickerReadOnlyField(
    label: String,
    valueText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconDescription: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val design = LocalIxhDesign.current
    val fieldShape = RoundedCornerShape(topStart = 18.dp, topEnd = 11.dp, bottomStart = 11.dp, bottomEnd = 20.dp)
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = design.resolvedInk,
            modifier = Modifier.padding(start = 4.dp, bottom = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .neubrutalShadow(
                    enabled = !design.isGlass,
                    cornerRadius = 15.dp,
                    offsetY = 2.8.dp,
                    offsetX = 2.dp,
                    shadowColor = design.resolvedShadowColor
                )
                .clip(fieldShape)
                .background(design.resolvedSurface, fieldShape)
                .border(if (design.isGlass) 1.3.dp else 2.2.dp, design.resolvedOutline, fieldShape)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = iconDescription,
                tint = design.resolvedInk,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = design.resolvedInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
