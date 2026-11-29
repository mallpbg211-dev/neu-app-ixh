package com.example.data.repository

import com.example.data.local.ActivityLogEntity
import com.example.data.local.IxHubDao
import com.example.data.local.NotificationEntity
import com.example.data.local.SyncQueueEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Helper bersama untuk pencatatan Audit Log, antrean sinkronisasi offline-first,
 * dan notifikasi terdeduplikasi di lapisan repository.
 */
internal class RepositoryAuditSupport(private val dao: IxHubDao) {

    fun currentWibTimeLabel(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy • HH.mm 'WIB'", Locale("id", "ID"))
        sdf.timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        return sdf.format(Date())
    }

    suspend fun logActivity(
        category: String,
        operationType: String,
        statusLabel: String,
        actorName: String,
        actorRole: String,
        actionTitle: String,
        detailText: String,
        targetUser: String,
        beforeValue: String,
        afterValue: String,
        reason: String,
        dayHeader: String = "HARI INI",
        timeWib: String = currentWibTimeLabel()
    ) {
        dao.insertActivityLog(
            ActivityLogEntity(
                category = category,
                operationType = operationType,
                statusLabel = statusLabel,
                actorName = actorName,
                actorRole = actorRole,
                actionTitle = actionTitle,
                detailText = detailText,
                targetUser = targetUser,
                beforeValue = beforeValue,
                afterValue = afterValue,
                reason = reason,
                dayHeader = dayHeader,
                timeWib = timeWib
            )
        )
    }

    suspend fun enqueueSyncMutation(
        eventId: String,
        entityType: String,
        operation: String,
        summary: String,
        conflictRule: String,
        actorName: String
    ) {
        dao.insertSyncQueueItem(
            SyncQueueEntity(
                eventId = eventId,
                entityType = entityType,
                operation = operation,
                summary = summary,
                status = "PENDING",
                conflictRule = conflictRule,
                actorName = actorName
            )
        )
    }

    suspend fun emitNotificationIfAbsent(
        eventKey: String,
        title: String,
        subtitle: String,
        category: String,
        targetRoute: String,
        timeLabel: String = "Baru saja"
    ) = withContext(Dispatchers.IO) {
        if (eventKey.isNotBlank()) {
            val existing = dao.findNotificationByEventKey(eventKey)
            if (existing != null) return@withContext
        }
        dao.insertNotification(
            NotificationEntity(
                title = title,
                subtitle = subtitle,
                timeLabel = timeLabel,
                dayGroup = "HARI INI",
                category = category,
                isUnread = true,
                targetRoute = targetRoute,
                eventKey = eventKey
            )
        )
    }
}
