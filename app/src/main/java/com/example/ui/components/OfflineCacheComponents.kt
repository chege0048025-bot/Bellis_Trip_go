package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.OfflineCacheMetadataEntity
import com.example.ui.theme.BellisCard
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisCreamSurface
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisGoldInk
import com.example.ui.theme.BellisInkPrimary
import com.example.ui.theme.BellisInkSecondary
import com.example.ui.theme.BellisProductBorder
import com.example.ui.theme.BellisProductCard
import com.example.ui.theme.BellisSuccess
import com.example.ui.theme.BellisSuccessInk
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import com.example.ui.theme.BellisTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OfflineCacheStatusBanner(
    isOnline: Boolean,
    cacheMetadata: OfflineCacheMetadataEntity,
    mode: String, // "menu" or "orders"
    onRefreshCache: () -> Unit,
    modifier: Modifier = Modifier,
    lightSurface: Boolean = !BellisTheme.colors.isDark
) {
    val colors = BellisTheme.colors
    val syncMillis = if (mode == "orders") {
        cacheMetadata.lastOrderSyncedAtMillis
    } else {
        cacheMetadata.lastCatalogSyncedAtMillis
    }
    val timeLabel = remember(syncMillis) {
        if (syncMillis <= 0L) "Ready locally"
        else SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(syncMillis))
    }

    val summaryText = if (mode == "orders") {
        if (isOnline) {
            "Offline cache active · ${cacheMetadata.cachedOrderCount} saved trips · Synced $timeLabel"
        } else {
            "No campus internet · Viewing ${cacheMetadata.cachedOrderCount} cached deliveries locally"
        }
    } else {
        if (isOnline) {
            "Offline cache ready · ${cacheMetadata.cachedHotelCount} hotels & ${cacheMetadata.cachedMenuItemCount} meals · Synced $timeLabel"
        } else {
            "Offline Mode · Browsing ${cacheMetadata.cachedHotelCount} cached kitchens (${cacheMetadata.cachedMenuItemCount} meals)"
        }
    }

    val accent = if (isOnline) colors.successInk else colors.goldInk
    val containerColor = if (isOnline) colors.surface else colors.surfaceElevated
    val borderColor = if (isOnline) colors.border else BellisGold.copy(alpha = 0.55f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("offline_cache_banner_$mode"),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                contentDescription = if (isOnline) "Connected with offline cache ready" else "Offline cached mode",
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isOnline) "CAMPUS CACHE SYNCED" else "OFFLINE CAMPUS CACHE",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isOnline) colors.textSecondary else colors.textPrimary
                )
            }
            if (isOnline) {
                Surface(
                    onClick = onRefreshCache,
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("offline_cache_refresh_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Sync,
                            contentDescription = "Refresh offline cache",
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Sync",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = BellisGold
                ) {
                    Text(
                        text = "OFFLINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = BellisDarkText,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
