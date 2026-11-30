package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BillPaymentStatus
import com.example.data.local.CashTransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.WaNumberStatus
import com.example.ui.components.BlobExpression
import com.example.ui.components.BlobMascotState
import com.example.ui.components.ChipTone
import com.example.ui.components.IxhAlertBanner
import com.example.ui.components.IxhBlobMascot
import com.example.ui.components.IxhCard
import com.example.ui.components.IxhCircleIcon
import com.example.ui.components.IxhDateHeaderBadge
import com.example.ui.components.IxhEmptyStateCard
import com.example.ui.components.IxhOrganicModuleBanner
import com.example.ui.components.IxhOrganicWaveDivider
import com.example.ui.components.IxhPrimaryButton
import com.example.ui.components.IxhSculptedFab
import com.example.ui.components.IxhSculptedFilterChip
import com.example.ui.components.IxhSculptedSectionHeader
import com.example.ui.components.IxhSecondaryButton
import com.example.ui.components.IxhSegmentedTabs
import com.example.ui.components.IxhStatusChip
import com.example.ui.components.IxhStyledTextField
import com.example.ui.components.IxhSubScreenTopBar
import com.example.ui.components.IxhSystemIconType
import com.example.ui.components.IxhTopBrandHeader
import com.example.ui.components.IxhWaBubblePreview
import com.example.ui.components.formatIndonesianWaPhone
import com.example.ui.components.formatWaStatusLabel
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
import com.example.ui.theme.IxhPopCoralBg
import com.example.ui.theme.IxhPopLavender
import com.example.ui.theme.IxhPopLavenderBg
import com.example.ui.theme.IxhPopMint
import com.example.ui.theme.IxhPopMintBg
import com.example.ui.theme.IxhRed
import com.example.ui.theme.IxhRedBg
import com.example.ui.theme.IxhSurfaceMuted
import com.example.ui.theme.IxhTextSecondary
import com.example.ui.theme.IxhWhite
import com.example.ui.theme.IxhYellow
import com.example.ui.theme.IxhYellowLight
import com.example.ui.theme.LocalIxhDesign
import com.example.ui.viewmodel.AppScreenRoute
import java.text.NumberFormat
import java.util.Locale

private fun formatIdr(amount: Int): String {
    val nf = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp${nf.format(amount)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashMainTabScreen(
    activeUser: UserEntity,
    users: List<UserEntity>,
    transactions: List<CashTransactionEntity>,
    unreadNotificationCount: Int,
    selectedTabIndex: Int,
    onSelectTabIndex: (Int) -> Unit,
    onNavigate: (AppScreenRoute) -> Unit,
    onOpenTransactionDetail: (CashTransactionEntity) -> Unit,
    onOpenBillVerifyDetail: (UserEntity) -> Unit,
    onOpenRoleSwitcher: () -> Unit
) {
    val isSiswa = activeUser.role == UserRole.SISWA.name
    var showEmptyBillPreview by remember { mutableStateOf(false) }
    var showStatusInfoSheet by remember { mutableStateOf(false) }
    var billFilterIndex by remember { mutableIntStateOf(0) } // 0=Semua, 1=Belum, 2=Lunas, 3=Tunggakan

    val paidCount = users.count { it.billStatus == BillPaymentStatus.LUNAS.name }
    val unpaidCount = users.count { it.billStatus == BillPaymentStatus.BELUM.name }
    val arrearsCount = users.count { it.billStatus == BillPaymentStatus.TUNGGAKAN.name }
    val totalStudents = users.size
    val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense
    val incomeCount = transactions.count { it.isIncome }
    val expenseCount = transactions.count { !it.isIncome }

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
                onRoleBadgeClick = onOpenRoleSwitcher
            )

            IxhDateHeaderBadge()

            IxhOrganicModuleBanner(
                eyebrowTag = "BUKU BESAR & TAGIHAN",
                title = "Kas Kelas IX-H",
                subtitle = "Buku kas transparan & rekap iuran siswa tercatat otomatis",
                iconType = IxhSystemIconType.KAS,
                trailingContent = {
                    IxhStatusChip(
                        text = if (isSiswa) "Tagihan Saya" else "Riwayat & Ekspor",
                        tone = ChipTone.OUTLINE_YELLOW,
                        modifier = Modifier.clickable {
                            if (isSiswa) {
                                onNavigate(AppScreenRoute.STUDENT_MY_BILLS)
                            } else {
                                onNavigate(AppScreenRoute.CASH_HISTORY_EXPORT)
                            }
                        }
                    )
                }
            )

            IxhSegmentedTabs(
                tabs = listOf("Transaksi", "Tagihan"),
                selectedIndex = selectedTabIndex,
                onTabSelected = onSelectTabIndex,
                badgeMap = mapOf(1 to (unpaidCount + arrearsCount)),
                activeColor = IxhPopLavender
            )

            if (selectedTabIndex == 0) {
                val cashDesign = LocalIxhDesign.current
                // Sculpted Vault / Banknote Ledger Card (Pop Lavender + Mint/Coral Pods)
                IxhCard(
                    backgroundColor = IxhPopLavenderBg,
                    hasHardShadow = true,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    // Bold Pop Lavender Vault Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(IxhPopLavender)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SALDO KAS TERKONFIRMASI",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IxhInk,
                            letterSpacing = 0.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(IxhPopMint)
                                .border(1.4.dp, IxhInk, RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "AUDIT AKTIF",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IxhInk
                            )
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(cashDesign.resolvedOutline))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = formatIdr(netBalance),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = cashDesign.resolvedInk
                        )
                        Text(
                            text = "Dihitung langsung dari transaksi masuk & keluar tercatat",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = cashDesign.resolvedTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val podShape = RoundedCornerShape(topStart = 14.dp, topEnd = 9.dp, bottomStart = 9.dp, bottomEnd = 14.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .neubrutalShadow(
                                        enabled = !cashDesign.isGlass,
                                        cornerRadius = 13.dp,
                                        offsetX = 2.2.dp,
                                        offsetY = 3.dp,
                                        shadowColor = cashDesign.resolvedShadowColor
                                    )
                                    .clip(podShape)
                                    .background(cashDesign.resolvedPopMintBg)
                                    .border(2.2.dp, cashDesign.resolvedOutline, podShape)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "Total Pemasukan",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cashDesign.resolvedInk
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatIdr(totalIncome),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cashDesign.resolvedSuccessText
                                )
                                Text(
                                    text = "$incomeCount transaksi masuk",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cashDesign.resolvedTextSecondary
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .neubrutalShadow(
                                        enabled = !cashDesign.isGlass,
                                        cornerRadius = 13.dp,
                                        offsetX = 2.2.dp,
                                        offsetY = 3.dp,
                                        shadowColor = cashDesign.resolvedShadowColor
                                    )
                                    .clip(podShape)
                                    .background(cashDesign.resolvedPopCoralBg)
                                    .border(2.2.dp, cashDesign.resolvedOutline, podShape)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "Total Pengeluaran",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cashDesign.resolvedInk
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatIdr(totalExpense),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cashDesign.resolvedErrorText
                                )
                                Text(
                                    text = "$expenseCount transaksi keluar",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cashDesign.resolvedTextSecondary
                                )
                            }
                        }
                    }
                }

                // Active Bill quick summary card
                IxhCard(
                    backgroundColor = IxhWhite,
                    leftStripeColor = IxhPopLavender,
                    hasHardShadow = true,
                    onClick = { onSelectTabIndex(1) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tagihan Aktif • Kas Kelas IX-H",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = cashDesign.resolvedInk
                            )
                            Text(
                                text = "$paidCount/$totalStudents lunas • $unpaidCount belum • $arrearsCount tunggakan",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = cashDesign.resolvedTextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(IxhPopLavender)
                                .border(1.6.dp, cashDesign.resolvedOutline, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Kelola →",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = IxhInk
                            )
                        }
                    }
                }

                IxhOrganicWaveDivider()

                IxhSculptedSectionHeader(
                    title = "Transaksi Terbaru",
                    actionLabel = "Semua",
                    onActionClick = { onNavigate(AppScreenRoute.CASH_HISTORY_EXPORT) }
                )

                if (transactions.isEmpty()) {
                    IxhEmptyStateCard(
                        title = "Belum ada transaksi kas.",
                        subtitle = "Pemasukan dan pengeluaran kas kelas IX-H yang dicatat Bendahara atau Admin akan tampil di sini.",
                        mascotState = BlobMascotState.IDLE,
                        actionText = if (!isSiswa) "+ Catat Transaksi" else null,
                        onActionClick = if (!isSiswa) ({ onNavigate(AppScreenRoute.CASH_ADD_TRANSACTION) }) else null,
                        testTag = "kas_empty_transactions"
                    )
                } else {
                    transactions.forEach { tx ->
                        CashTransactionRowCard(
                            tx = tx,
                            onClick = { onOpenTransactionDetail(tx) }
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showStatusInfoSheet = true }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Info Status Tagihan",
                            tint = IxhInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Arti Status Tagihan",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = IxhInk
                        )
                    }
                    if (users.isNotEmpty()) {
                        Text(
                            text = if (showEmptyBillPreview) "Lihat Periode Aktif" else "Pratinjau Kosong",
                            style = MaterialTheme.typography.labelSmall,
                            color = IxhTextSecondary,
                            modifier = Modifier.clickable { showEmptyBillPreview = !showEmptyBillPreview }
                        )
                    }
                }

                if (showEmptyBillPreview || users.isEmpty()) {
                    IxhEmptyStateCard(
                        title = "Belum ada tagihan kas.",
                        subtitle = "Buat periode tagihan kas baru atau tambahkan data siswa agar status tagihan tercatat per siswa.",
                        mascotState = BlobMascotState.IDLE,
                        actionText = if (!isSiswa) "+ Buat Tagihan Pertama" else null,
                        onActionClick = if (!isSiswa) ({ onNavigate(AppScreenRoute.BILLS_CREATE) }) else null,
                        testTag = "kas_empty_bills"
                    )
                } else {
                    val paidRatio = if (totalStudents > 0) paidCount.toFloat() / totalStudents.toFloat() else 0f
                    val paidPct = if (totalStudents > 0) (paidCount * 100) / totalStudents else 0
                    IxhCard(
                        backgroundColor = IxhYellowLight,
                        borderColor = IxhInk,
                        hasHardShadow = true
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PERIODE AKTIF",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IxhInk
                            )
                            IxhStatusChip(
                                text = "Kas Mingguan",
                                tone = ChipTone.YELLOW
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tagihan Kas Kelas IX-H",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = IxhInk
                        )
                        Text(
                            text = "Rp6.000 / siswa • Target ${formatIdr(totalStudents * 6000)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IxhTextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { paidRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.8.dp, IxhInk, RoundedCornerShape(6.dp)),
                            color = IxhGreen,
                            trackColor = IxhWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Terkumpul ${formatIdr(paidCount * 6000)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = IxhInk
                            )
                            Text(
                                text = "$paidPct% ($paidCount/$totalStudents)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = IxhGreenText
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IxhStatusChip(text = "Lunas $paidCount", tone = ChipTone.GREEN)
                            IxhStatusChip(text = "Belum $unpaidCount", tone = ChipTone.YELLOW)
                            IxhStatusChip(text = "Tunggakan $arrearsCount", tone = ChipTone.RED)
                        }

                        if (!isSiswa) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IxhPrimaryButton(
                                    text = "Ingatkan (${unpaidCount + arrearsCount})",
                                    onClick = { onNavigate(AppScreenRoute.BILLS_REMINDER_SEND) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "remind_unpaid_button"
                                )
                                IxhSecondaryButton(
                                    text = "+ Tagihan",
                                    onClick = { onNavigate(AppScreenRoute.BILLS_CREATE) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "create_bill_button"
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                            IxhPrimaryButton(
                                text = "Lihat Kartu Tagihan Kas Saya",
                                onClick = { onNavigate(AppScreenRoute.STUDENT_MY_BILLS) }
                            )
                        }
                    }

                    // Filter chips for students list
                    val filterLabels = listOf(
                        "Semua ($totalStudents)",
                        "Belum ($unpaidCount)",
                        "Lunas ($paidCount)",
                        "Tunggakan ($arrearsCount)"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filterLabels.forEachIndexed { idx, label ->
                            IxhSculptedFilterChip(
                                label = label,
                                selected = billFilterIndex == idx,
                                onClick = { billFilterIndex = idx }
                            )
                        }
                    }

                    val filteredStudents = users.filter { u ->
                        when (billFilterIndex) {
                            1 -> u.billStatus == BillPaymentStatus.BELUM.name
                            2 -> u.billStatus == BillPaymentStatus.LUNAS.name
                            3 -> u.billStatus == BillPaymentStatus.TUNGGAKAN.name
                            else -> true
                        }
                    }.sortedWith(
                        compareBy<UserEntity> {
                            when (it.billStatus) {
                                BillPaymentStatus.TUNGGAKAN.name -> 0
                                BillPaymentStatus.BELUM.name -> 1
                                else -> 2
                            }
                        }.thenBy { it.absenNo }
                    )

                    if (filteredStudents.isEmpty()) {
                        IxhEmptyStateCard(
                            title = "Tidak ada siswa di kategori ini.",
                            subtitle = "Coba pilih filter 'Semua' untuk melihat seluruh daftar tagihan anggota kelas IX-H.",
                            mascotState = BlobMascotState.IDLE
                        )
                    } else {
                        filteredStudents.forEach { student ->
                            StudentBillRowItem(
                                student = student,
                                canVerify = !isSiswa,
                                onClick = {
                                    if (!isSiswa) {
                                        onOpenBillVerifyDetail(student)
                                    } else if (student.username == activeUser.username) {
                                        onNavigate(AppScreenRoute.STUDENT_MY_BILLS)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        // FAB + Catat Transaksi / Buat Tagihan for Admin/Pengurus
        if (!isSiswa) {
            IxhSculptedFab(
                icon = Icons.Outlined.Add,
                contentDescription = "Tambah Transaksi atau Tagihan",
                testTag = "kas_fab_add",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp),
                onClick = {
                    if (selectedTabIndex == 0) {
                        onNavigate(AppScreenRoute.CASH_ADD_TRANSACTION)
                    } else {
                        onNavigate(AppScreenRoute.BILLS_CREATE)
                    }
                }
            )
        }
    }

    // Bottom Sheet: Arti Status Tagihan (Storyboard 32B)
    if (showStatusInfoSheet) {
        val design = LocalIxhDesign.current
        ModalBottomSheet(
            onDismissRequest = { showStatusInfoSheet = false },
            containerColor = design.resolvedSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Arti Status Tagihan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IxhStatusChip(text = "Lunas", tone = ChipTone.GREEN)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sudah dibayar & dikonfirmasi bendahara. Otomatis masuk ke Saldo Kas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedInk,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IxhStatusChip(text = "Belum", tone = ChipTone.YELLOW)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tagihan periode ini masih berjalan (sebelum lewat jatuh tempo).",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedInk,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IxhStatusChip(text = "Tunggakan", tone = ChipTone.RED)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Melewati batas jatuh tempo atau ada sisa tagihan minggu sebelumnya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedInk,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                IxhPrimaryButton(
                    text = "Mengerti",
                    onClick = { showStatusInfoSheet = false }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CashTransactionRowCard(
    tx: CashTransactionEntity,
    onClick: () -> Unit
) {
    IxhCard(
        backgroundColor = IxhWhite,
        onClick = onClick,
        contentPadding = PaddingValues(11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IxhCircleIcon(
                icon = if (tx.isIncome) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                bgColor = if (tx.isIncome) IxhGreenBg else IxhRedBg,
                iconTint = if (tx.isIncome) IxhGreen else IxhRed,
                size = 34.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = LocalIxhDesign.current.resolvedInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tx.dateTimeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalIxhDesign.current.resolvedTextSecondary
                    )
                    if (tx.isFromBill) {
                        IxhStatusChip(text = "Tagihan", tone = ChipTone.BLUE)
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = (if (tx.isIncome) "+" else "-") + formatIdr(tx.amount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (tx.isIncome) IxhGreen else IxhRed
            )
        }
    }
}

@Composable
private fun StudentBillRowItem(
    student: UserEntity,
    canVerify: Boolean,
    onClick: () -> Unit
) {
    val (chipText, chipTone) = when (student.billStatus) {
        BillPaymentStatus.LUNAS.name -> "Lunas" to ChipTone.GREEN
        BillPaymentStatus.TUNGGAKAN.name -> "Tunggakan" to ChipTone.RED
        else -> "Belum" to ChipTone.YELLOW
    }
    IxhCard(
        backgroundColor = IxhWhite,
        onClick = onClick,
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .neubrutalShadow(cornerRadius = 16.dp, offsetX = 1.4.dp, offsetY = 1.8.dp)
                    .clip(CircleShape)
                    .background(IxhYellowLight)
                    .border(1.8.dp, IxhInk, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "%02d".format(student.absenNo),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = LocalIxhDesign.current.resolvedInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = when (student.billStatus) {
                    BillPaymentStatus.LUNAS.name -> "${formatIdr(student.billAmount)} • Dibayar ${student.paidDate.ifEmpty { "Hari ini" }} (${student.paidMethod.ifEmpty { "Tunai" }})"
                    BillPaymentStatus.TUNGGAKAN.name -> "${formatIdr(student.billAmount)} (2 minggu) • WA Terkirim"
                    else -> "${formatIdr(student.billAmount)} • WA ${student.deliveryStatus}"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (student.billStatus == BillPaymentStatus.TUNGGAKAN.name) LocalIxhDesign.current.resolvedErrorText else LocalIxhDesign.current.resolvedTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IxhStatusChip(text = chipText, tone = chipTone)
            if (canVerify) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = "Lihat detail pembayaran",
                    tint = LocalIxhDesign.current.resolvedTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AddCashTransactionScreen(
    actorName: String,
    onSave: (title: String, amount: Int, isIncome: Boolean, dateLabel: String, proofNote: String) -> Unit,
    onBack: () -> Unit
) {
    var typeIndex by remember { mutableIntStateOf(0) }
    var amountText by remember { mutableStateOf("") }
    var titleText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("Hari ini") }
    var hasProofAttached by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Catat Transaksi", onBack = onBack)

        IxhDateHeaderBadge()

        IxhOrganicModuleBanner(
            eyebrowTag = "JURNAL KAS IX-H",
            title = "Input Transaksi Baru",
            subtitle = "Dicatat oleh $actorName • Otomatis perbarui saldo kas kelas",
            iconType = IxhSystemIconType.KAS
        )

        IxhAlertBanner(
            text = "Pembayaran kas siswa dicatat otomatis dari tab Tagihan.",
            tone = ChipTone.BLUE
        )

        IxhSculptedSectionHeader(title = "Jenis & Rincian")
        IxhSegmentedTabs(
            tabs = listOf("Pemasukan Lain", "Pengeluaran"),
            selectedIndex = typeIndex,
            onTabSelected = { typeIndex = it }
        )

        IxhStyledTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
            label = "Nominal (Rp)",
            placeholder = "Contoh: 25000",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        IxhStyledTextField(
            value = titleText,
            onValueChange = { titleText = it },
            label = "Keterangan",
            placeholder = "Contoh: Beli spidol & penghapus papan"
        )

        IxhStyledTextField(
            value = dateText,
            onValueChange = { dateText = it },
            label = "Tanggal",
            placeholder = "Hari ini"
        )

        IxhSculptedSectionHeader(
            title = if (typeIndex == 1) "Bukti Nota (Wajib Pengeluaran)" else "Bukti Transaksi (Opsional)"
        )
        IxhCard(
            backgroundColor = if (hasProofAttached) IxhGreenBg else IxhSurfaceMuted,
            borderColor = IxhInk,
            hasHardShadow = true,
            onClick = { hasProofAttached = !hasProofAttached }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddAPhoto,
                    contentDescription = null,
                    tint = if (hasProofAttached) IxhGreenText else IxhInk
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasProofAttached) "Bukti nota siap dilampirkan (Ketuk untuk lepas)" else "+ Lampirkan Catatan Bukti Nota",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (hasProofAttached) IxhGreenText else IxhInk
                )
            }
        }

        if (errorMsg != null) {
            IxhAlertBanner(text = errorMsg!!, tone = ChipTone.RED)
        }

        Spacer(modifier = Modifier.height(6.dp))
        IxhPrimaryButton(
            text = "Simpan Transaksi",
            onClick = {
                val amt = amountText.toIntOrNull() ?: 0
                if (amt <= 0 || titleText.isBlank()) {
                    errorMsg = "Nominal dan keterangan wajib diisi."
                } else if (typeIndex == 1 && !hasProofAttached) {
                    errorMsg = "Foto bukti nota wajib dilampirkan untuk transaksi Pengeluaran."
                } else {
                    onSave(
                        titleText.trim(),
                        amt,
                        typeIndex == 0,
                        "$dateText • Baru saja",
                        if (hasProofAttached) "Bukti nota terlampir" else "Dicatat manual"
                    )
                }
            },
            testTag = "save_transaction_button"
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun CashTransactionDetailScreen(
    tx: CashTransactionEntity?,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Detail Transaksi", onBack = onBack)

        if (tx == null) {
            IxhEmptyStateCard(
                title = "Transaksi tidak ditemukan.",
                subtitle = "Pilih salah satu transaksi kas dari daftar untuk melihat rinciannya.",
                actionText = "Kembali",
                onActionClick = onBack
            )
            return@Column
        }

        val item = tx
        IxhCard(
            backgroundColor = if (item.isIncome) IxhGreenBg else IxhRedBg,
            borderColor = IxhInk,
            hasHardShadow = true,
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IxhStatusChip(
                        text = if (item.isIncome) "Pemasukan" else "Pengeluaran",
                        tone = if (item.isIncome) ChipTone.GREEN else ChipTone.RED
                    )
                    if (item.isFromBill) {
                        IxhStatusChip(text = "Dari tagihan", tone = ChipTone.BLUE)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = (if (item.isIncome) "+" else "-") + formatIdr(item.amount),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (item.isIncome) IxhGreenText else IxhRed
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
            }
        }

        IxhCard(backgroundColor = IxhWhite) {
            DetailKeyValRow("Periode", item.periodName)
            DetailKeyValRow("Siswa / Pihak", item.studentName.ifEmpty { "Kas Kelas IX-H" })
            DetailKeyValRow("Tanggal", item.dateTimeLabel)
            DetailKeyValRow("Metode", item.paymentMethod)
            DetailKeyValRow("Dikonfirmasi oleh", item.confirmedBy.ifEmpty { "Bendahara / Admin" })
        }

        IxhCard(backgroundColor = IxhWhite) {
            IxhSculptedSectionHeader(title = "Catatan & Bukti")
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .neubrutalShadow(cornerRadius = 12.dp, offsetX = 1.8.dp, offsetY = 2.4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(IxhYellowLight.copy(alpha = 0.45f))
                    .border(2.dp, IxhInk, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = IxhInk
                    )
                    Text(
                        text = item.proofNote.ifEmpty { "Catatan transaksi tersimpan di buku kas" },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = IxhInk
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailKeyValRow(label: String, value: String) {
    val design = LocalIxhDesign.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = design.resolvedTextSecondary,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = design.resolvedInk,
            modifier = Modifier.weight(1f, fill = false),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CashHistoryExportScreen(
    transactions: List<CashTransactionEntity>,
    onOpenTransactionDetail: (CashTransactionEntity) -> Unit,
    onExportToast: (String) -> Unit,
    onBack: () -> Unit
) {
    var filterIdx by remember { mutableIntStateOf(0) } // 0=Semua, 1=Masuk, 2=Keluar, 3=Dari tagihan

    val filtered = transactions.filter {
        when (filterIdx) {
            1 -> it.isIncome
            2 -> !it.isIncome
            3 -> it.isFromBill
            else -> true
        }
    }

    val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Riwayat & Ekspor Kas", onBack = onBack)

        IxhDateHeaderBadge()

        IxhCard(backgroundColor = IxhYellowLight, hasHardShadow = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rekapitulasi Kas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
                IxhStatusChip(
                    text = "Saldo ${formatIdr(netBalance)}",
                    tone = if (netBalance >= 0) ChipTone.GREEN else ChipTone.RED
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Masuk: ${formatIdr(totalIncome)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhGreenText
                )
                Text(
                    text = "Keluar: ${formatIdr(totalExpense)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhRed
                )
            }
        }

        val filters = listOf("Semua", "Masuk", "Keluar", "Dari tagihan")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEachIndexed { idx, label ->
                IxhSculptedFilterChip(
                    label = label,
                    selected = filterIdx == idx,
                    onClick = { filterIdx = idx }
                )
            }
        }

        IxhOrganicWaveDivider()

        if (filtered.isEmpty()) {
            IxhEmptyStateCard(
                title = "Belum ada transaksi kas.",
                subtitle = "Transaksi kas yang sudah dicatat akan muncul di daftar riwayat ini."
            )
        } else {
            filtered.forEach { tx ->
                CashTransactionRowCard(tx = tx, onClick = { onOpenTransactionDetail(tx) })
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IxhSecondaryButton(
                text = "Ekspor PDF",
                icon = Icons.Outlined.Download,
                onClick = { onExportToast("Laporan Kas Kelas IX-H (PDF) berhasil disiapkan") },
                enabled = filtered.isNotEmpty(),
                modifier = Modifier.weight(1f)
            )
            IxhPrimaryButton(
                text = "Ekspor Excel",
                icon = Icons.Outlined.Download,
                onClick = { onExportToast("Laporan Kas Kelas IX-H (XLSX) berhasil disiapkan") },
                enabled = filtered.isNotEmpty(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun CreateBillScreen(
    defaultAmount: Int = 6000,
    onContinueToPreview: () -> Unit,
    onSaveDraftOnly: () -> Unit,
    onBack: () -> Unit,
    onPreviewWithData: ((billTitle: String, amount: Int, dueDate: String) -> Unit)? = null
) {
    var billName by remember { mutableStateOf("Kas Mingguan Kelas IX-H") }
    var amountText by remember { mutableStateOf(defaultAmount.toString()) }
    var dueDateText by remember { mutableStateOf("Jumat Minggu Ini") }
    var targetOption by remember { mutableIntStateOf(0) }
    var formError by remember { mutableStateOf<String?>(null) }

    val amountInt = amountText.toIntOrNull() ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Buat Tagihan Kas", onBack = onBack)

        IxhOrganicModuleBanner(
            eyebrowTag = "TAGIHAN PERIODE BARU",
            title = "Atur Iuran Kelas IX-H",
            subtitle = "Terapkan otomatis ke daftar tagihan anggota kelas",
            iconType = IxhSystemIconType.TAGIHAN
        )

        IxhStyledTextField(
            value = billName,
            onValueChange = { billName = it },
            label = "Nama Periode Tagihan"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IxhStyledTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() }; formError = null },
                label = "Nominal / Siswa (Rp)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            IxhStyledTextField(
                value = dueDateText,
                onValueChange = { dueDateText = it; formError = null },
                label = "Jatuh Tempo",
                modifier = Modifier.weight(1f)
            )
        }

        IxhSculptedSectionHeader(title = "Target Penerima")
        IxhSegmentedTabs(
            tabs = listOf("Semua Anggota Aktif", "Pilih Tertentu"),
            selectedIndex = targetOption,
            onTabSelected = { targetOption = it }
        )

        IxhCard(
            backgroundColor = IxhYellowLight,
            borderColor = IxhInk
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Nominal Iuran per Siswa",
                        style = MaterialTheme.typography.labelSmall,
                        color = IxhTextSecondary
                    )
                    Text(
                        text = "Otomatis diterapkan ke anggota terdaftar",
                        style = MaterialTheme.typography.bodySmall,
                        color = IxhInk
                    )
                }
                Text(
                    text = formatIdr(if (amountInt > 0) amountInt else defaultAmount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
            }
        }

        formError?.let {
            IxhAlertBanner(text = it, tone = ChipTone.RED)
        }

        IxhPrimaryButton(
            text = "Lanjut ke Pratinjau WhatsApp →",
            onClick = {
                if (billName.isBlank() || amountInt <= 0) {
                    formError = "Nama periode dan nominal (> 0) wajib diisi."
                } else {
                    formError = null
                    val finalDue = dueDateText.trim().ifBlank { "Jumat Minggu Ini" }
                    if (onPreviewWithData != null) {
                        onPreviewWithData(billName.trim(), amountInt, finalDue)
                    } else {
                        onContinueToPreview()
                    }
                }
            }
        )
        IxhSecondaryButton(
            text = "Simpan Tanpa Kirim WA",
            onClick = {
                if (billName.isBlank() || amountInt <= 0) {
                    formError = "Nama periode dan nominal (> 0) wajib diisi."
                } else {
                    formError = null
                    onSaveDraftOnly()
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BillPreviewScheduleScreen(
    onSendAndCreate: () -> Unit,
    onNavigateProblematicNumbers: () -> Unit,
    onBack: () -> Unit,
    billTitle: String = "Kas Mingguan Kelas IX-H",
    amount: Int = 6000,
    dueDate: String = "minggu ini"
) {
    var scheduleMode by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Pratinjau & Jadwal WA", onBack = onBack)

        IxhSculptedSectionHeader(title = "Pratinjau Pesan WhatsApp")

        IxhWaBubblePreview(
            senderTitle = "IX-H Hub • $billTitle",
            messageBody = "Halo *{nama}*,\nTagihan *$billTitle* sebesar *${formatIdr(amount)}* jatuh tempo pada $dueDate.\n\nBayar ke Bendahara atau balas pesan ini dengan foto bukti transfer.\n\nBalas STOP untuk berhenti menerima pesan.",
            timeLabel = "08.00"
        )

        IxhCard(backgroundColor = IxhWhite) {
            Text(
                text = "VALIDASI NOMOR PENERIMA",
                style = MaterialTheme.typography.labelSmall,
                color = IxhTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Pesan hanya dikirim ke anggota dengan nomor WhatsApp berstatus Valid dan tidak memilih STOP.",
                style = MaterialTheme.typography.bodySmall,
                color = IxhInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Cek & Perbaiki Nomor Bermasalah →",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = IxhBlue,
                modifier = Modifier.clickable(onClick = onNavigateProblematicNumbers)
            )
        }

        Text(
            text = "WAKTU PENGIRIMAN",
            style = MaterialTheme.typography.labelSmall,
            color = IxhTextSecondary
        )
        IxhSegmentedTabs(
            tabs = listOf("Kirim Sekarang", "Jadwalkan Otomatis"),
            selectedIndex = scheduleMode,
            onTabSelected = { scheduleMode = it }
        )

        IxhAlertBanner(
            text = "Anti-Blokir: Dikirim bertahap dengan jeda acak 8–20 detik antar siswa saat VPS Bot terhubung.",
            tone = ChipTone.YELLOW
        )

        IxhPrimaryButton(
            text = "Buat Tagihan & Catat Antrean WA",
            onClick = onSendAndCreate
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BillDeliveryStatusScreen(
    users: List<UserEntity>,
    onRetryFailed: () -> Unit,
    onNavigateProblematicNumbers: () -> Unit,
    onBack: () -> Unit
) {
    val validCount = users.count { it.waStatus == WaNumberStatus.VALID.name }
    val skippedCount = users.count { it.waStatus != WaNumberStatus.VALID.name }
    val failedCount = users.count { it.deliveryStatus == "Gagal" }
    val sentCount = (validCount - failedCount).coerceAtLeast(0)
    val progress = if (users.isNotEmpty()) sentCount.toFloat() / users.size.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Status Pengiriman WA", onBack = onBack)

        IxhCard(
            backgroundColor = IxhYellowLight,
            borderColor = IxhInk,
            hasHardShadow = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rekap Pengiriman Tagihan IX-H",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
                IxhStatusChip(
                    text = "${users.size} Anggota",
                    tone = ChipTone.OUTLINE_YELLOW
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.8.dp, IxhInk, RoundedCornerShape(6.dp)),
                color = IxhGreen,
                trackColor = LocalIxhDesign.current.resolvedSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IxhStatusChip(text = "Siap/Terkirim $sentCount", tone = ChipTone.GREEN)
                IxhStatusChip(text = "Gagal $failedCount", tone = ChipTone.RED)
                IxhStatusChip(text = "Belum Valid $skippedCount", tone = ChipTone.NEUTRAL)
            }
        }

        if (users.isEmpty()) {
            IxhEmptyStateCard(
                title = "Belum ada penerima.",
                subtitle = "Tambahkan anggota kelas terlebih dahulu agar status pengiriman tercatat."
            )
        } else {
            users.forEach { u ->
                val (badge, tone) = when {
                    u.waStatus != WaNumberStatus.VALID.name -> "Belum Valid (${formatWaStatusLabel(u.waStatus)})" to ChipTone.NEUTRAL
                    u.deliveryStatus == "Gagal" -> "Gagal" to ChipTone.RED
                    else -> u.deliveryStatus.ifBlank { "Siap Dikirim" } to ChipTone.GREEN
                }
                IxhCard(
                    backgroundColor = IxhWhite,
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${u.absenNo}. ${u.fullName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = LocalIxhDesign.current.resolvedInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatIndonesianWaPhone(u.phoneWa).ifBlank { "Nomor WA belum diisi" },
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalIxhDesign.current.resolvedTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IxhStatusChip(text = badge, tone = tone)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IxhPrimaryButton(
                text = "Kirim Ulang yang Gagal",
                onClick = onRetryFailed,
                enabled = failedCount > 0,
                modifier = Modifier.weight(1f)
            )
            IxhSecondaryButton(
                text = "Perbaiki Nomor",
                onClick = onNavigateProblematicNumbers,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BillVerifyDetailScreen(
    student: UserEntity?,
    actorName: String,
    actorRole: String,
    onMarkPaid: (UserEntity, String, String) -> Unit,
    onSendSingleReminder: (UserEntity) -> Unit,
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
        IxhSubScreenTopBar(title = "Verifikasi Pembayaran", onBack = onBack)

        if (student == null) {
            IxhEmptyStateCard(
                title = "Siswa belum dipilih.",
                subtitle = "Pilih salah satu anggota dari daftar tagihan untuk melakukan verifikasi.",
                actionText = "Kembali",
                onActionClick = onBack
            )
            return@Column
        }

        val target = student
        var selectedMethodIndex by remember { mutableIntStateOf(0) } // 0=Tunai, 1=Transfer, 2=QRIS
        val methods = listOf("Tunai", "Transfer", "QRIS")
        var noteText by remember { mutableStateOf("Dibayar langsung ke Bendahara di kelas") }
        var showConfirmMarkPaid by remember { mutableStateOf(false) }
        val isAlreadyPaid = target.billStatus == BillPaymentStatus.LUNAS.name
        val nominal = if (target.billAmount > 0) target.billAmount else 6000

        if (showConfirmMarkPaid) {
            AlertDialog(
                onDismissRequest = { showConfirmMarkPaid = false },
                shape = RoundedCornerShape(28.dp),
                containerColor = LocalIxhDesign.current.resolvedSurface,
                title = {
                    Text(
                        text = "Konfirmasi Pelunasan Kas",
                        fontWeight = FontWeight.ExtraBold,
                        color = LocalIxhDesign.current.resolvedInk
                    )
                },
                text = {
                    Text(
                        text = "Tandai tagihan ${target.fullName} sebesar ${formatIdr(nominal)} sebagai LUNAS via ${methods[selectedMethodIndex]}? Tindakan ini otomatis mencatat kas masuk.",
                        color = LocalIxhDesign.current.resolvedTextSecondary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConfirmMarkPaid = false
                            onMarkPaid(target, methods[selectedMethodIndex], noteText)
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Ya, Tandai Lunas", fontWeight = FontWeight.ExtraBold, color = LocalIxhDesign.current.resolvedSuccessText)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showConfirmMarkPaid = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Batal", color = LocalIxhDesign.current.resolvedTextSecondary)
                    }
                }
            )
        }

        IxhCard(
            backgroundColor = if (isAlreadyPaid) IxhGreenBg else IxhYellowLight,
            borderColor = IxhInk,
            hasHardShadow = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = target.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = LocalIxhDesign.current.resolvedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "No. Absen ${"%02d".format(target.absenNo)} • ${formatIndonesianWaPhone(target.phoneWa).ifBlank { "Tanpa WA" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalIxhDesign.current.resolvedTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IxhStatusChip(
                    text = if (isAlreadyPaid) "Lunas" else target.billStatus,
                    tone = if (isAlreadyPaid) ChipTone.GREEN else if (target.billStatus == BillPaymentStatus.TUNGGAKAN.name) ChipTone.RED else ChipTone.YELLOW
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Iuran Kas Kelas IX-H",
                    style = MaterialTheme.typography.bodySmall,
                    color = IxhInk
                )
                Text(
                    text = formatIdr(nominal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
            }
        }

        IxhCard(backgroundColor = IxhWhite) {
            Text(
                text = "PRATINJAU KONFIRMASI WHATSAPP",
                style = MaterialTheme.typography.labelSmall,
                color = IxhTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            IxhWaBubblePreview(
                senderTitle = target.fullName,
                messageBody = "Halo Bendahara, saya ingin mengonfirmasi pembayaran kas kelas sebesar ${formatIdr(nominal)}.",
                timeLabel = "Hari ini",
                outgoingReply = "Terima kasih ${target.fullName.substringBefore(" ")}, status kas Anda diverifikasi oleh $actorName."
            )
        }

        if (!isAlreadyPaid) {
            Text(
                text = "METODE PEMBAYARAN",
                style = MaterialTheme.typography.labelSmall,
                color = IxhTextSecondary
            )
            IxhSegmentedTabs(
                tabs = methods,
                selectedIndex = selectedMethodIndex,
                onTabSelected = { selectedMethodIndex = it }
            )

            IxhStyledTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = "Catatan Konfirmasi (Opsional)"
            )

            IxhPrimaryButton(
                text = "✓ Tandai Lunas (${formatIdr(nominal)})",
                onClick = { showConfirmMarkPaid = true },
                testTag = "mark_bill_paid_button"
            )

            IxhSecondaryButton(
                text = "Kirim Pengingat WA ke ${target.fullName.substringBefore(" ")}",
                onClick = { onSendSingleReminder(target) }
            )
        } else {
            IxhAlertBanner(
                text = "Tagihan ini sudah LUNAS pada ${target.paidDate.ifEmpty { "Hari ini" }} melalui ${target.paidMethod.ifEmpty { "Tunai" }} dan tercatat di Kas Kelas.",
                tone = ChipTone.GREEN
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BillReminderSendScreen(
    unpaidStudents: List<UserEntity>,
    onSendReminders: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    var toneIndex by remember { mutableIntStateOf(1) } // 0=Ramah, 1=Biasa, 2=Tegas
    val tones = listOf("Ramah", "Biasa", "Tegas")
    val targetCount = unpaidStudents.size
    val belumCount = unpaidStudents.count { it.billStatus == BillPaymentStatus.BELUM.name }
    val tunggakanCount = unpaidStudents.count { it.billStatus == BillPaymentStatus.TUNGGAKAN.name }

    val previewMessage = when (toneIndex) {
        0 -> "Halo *{nama}*, sekadar mengingatkan kas kelas sebesar *Rp6.000* jatuh tempo minggu ini. Yuk dibayar ke Bendahara ya, terima kasih!\nBalas STOP untuk berhenti."
        1 -> "Halo *{nama}*, pengingat tagihan kas kelas sebesar *Rp6.000* jatuh tempo minggu ini. Mohon segera dibayarkan ke Bendahara.\nBalas STOP untuk berhenti."
        else -> "PERINGATAN TAGIHAN: Halo *{nama}*, tagihan kas kelas sebesar *Rp6.000* sudah mendekati/melewati batas jatuh tempo. Segera lunasi ke Bendahara hari ini.\nBalas STOP untuk berhenti."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(title = "Kirim Pengingat WA", onBack = onBack)

        IxhCard(backgroundColor = IxhWhite) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$targetCount Siswa Belum Lunas / Tunggakan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = IxhInk
                    )
                    Text(
                        text = "$belumCount Belum bayar • $tunggakanCount Tunggakan",
                        style = MaterialTheme.typography.bodySmall,
                        color = IxhTextSecondary
                    )
                }
                IxhStatusChip(text = "$targetCount penerima", tone = ChipTone.YELLOW)
            }
        }

        Text(
            text = "PILIH NADA PESAN",
            style = MaterialTheme.typography.labelSmall,
            color = IxhTextSecondary
        )
        IxhSegmentedTabs(
            tabs = tones,
            selectedIndex = toneIndex,
            onTabSelected = { toneIndex = it }
        )

        IxhWaBubblePreview(
            senderTitle = "IX-H Hub • Pengingat (${tones[toneIndex]})",
            messageBody = previewMessage,
            timeLabel = "16.00"
        )

        IxhAlertBanner(
            text = "Jeda acak 8–20 detik antar pesan aktif otomatis agar nomor bot aman.",
            tone = ChipTone.BLUE
        )

        IxhPrimaryButton(
            text = "Kirim Pengingat ke $targetCount Siswa",
            onClick = { onSendReminders(targetCount, tones[toneIndex]) },
            enabled = targetCount > 0
        )
    }
}

@Composable
fun StudentMyBillsScreen(
    activeUser: UserEntity,
    onSwitchStudentDemo: (String) -> Unit,
    onSendProofToast: (String) -> Unit,
    onBack: () -> Unit
) {
    val isPaid = activeUser.billStatus == BillPaymentStatus.LUNAS.name
    val billAmt = activeUser.billAmount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ixhOrganicScreenBackdrop()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IxhSubScreenTopBar(
            title = "Tagihan Kas Saya",
            onBack = onBack
        )
        IxhOrganicWaveDivider()

        if (!isPaid && billAmt > 0) {
            IxhCard(
                backgroundColor = IxhYellow,
                hasHardShadow = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IxhStatusChip(text = "BELUM DIBAYAR", tone = ChipTone.RED)
                    Text(
                        text = "Status: ${activeUser.billStatus}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = IxhInk
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatIdr(billAmt),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = IxhInk
                )
                Text(
                    text = "Iuran Kas Kelas IX-H • ${activeUser.fullName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = IxhInk
                )
                Spacer(modifier = Modifier.height(10.dp))
                IxhCard(backgroundColor = IxhWhite) {
                    Text(
                        text = "CARA PEMBAYARAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = IxhTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "1. Tunai langsung ke Bendahara Kelas IX-H.\n2. Transfer / QRIS lalu kirim foto bukti lewat WhatsApp.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IxhInk
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                IxhPrimaryButton(
                    text = "Kirim Bukti Bayar via WhatsApp",
                    onClick = {
                        onSendProofToast("Menyiapkan format konfirmasi kas ${activeUser.fullName}...")
                    }
                )
            }
        } else {
            IxhCard(
                backgroundColor = IxhGreenBg,
                borderColor = IxhGreen,
                hasHardShadow = true,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IxhBlobMascot(expression = BlobExpression.SMILE_HAPPY, size = 56.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        IxhStatusChip(
                            text = if (isPaid) "LUNAS ✓" else "TIDAK ADA TAGIHAN",
                            tone = ChipTone.GREEN
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Halo, ${activeUser.fullName.substringBefore(" ")}!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = IxhInk
                        )
                        Text(
                            text = if (isPaid) {
                                "Kas kelas sebesar ${formatIdr(billAmt)} sudah dikonfirmasi LUNAS (${activeUser.paidMethod.ifBlank { "Tunai" }})."
                            } else {
                                "Saat ini belum ada tagihan kas aktif untuk akunmu."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = IxhGreenText
                        )
                    }
                }
            }
        }
    }
}
