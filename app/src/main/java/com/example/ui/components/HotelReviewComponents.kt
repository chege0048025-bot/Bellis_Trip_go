package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HotelEntity
import com.example.data.local.HotelReviewEntity
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisCreamSurface
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisGoldInk
import com.example.ui.theme.BellisGoldSoft
import com.example.ui.theme.BellisInkMuted
import com.example.ui.theme.BellisInkPrimary
import com.example.ui.theme.BellisInkSecondary
import com.example.ui.theme.BellisProductBorder
import com.example.ui.theme.BellisProductCard
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import com.example.ui.theme.BellisTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HotelReviewsSection(
    hotel: HotelEntity,
    reviews: List<HotelReviewEntity>,
    isSignedIn: Boolean,
    userEmail: String,
    onSubmitReview: (Long, String, Int, String) -> Unit,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier,
    lightSurface: Boolean = !BellisTheme.colors.isDark
) {
    val existingUserReview = remember(reviews, userEmail) {
        if (!isSignedIn || userEmail.isBlank()) null
        else reviews.firstOrNull { it.reviewerEmail.equals(userEmail, ignoreCase = true) }
    }
    var selectedStars by remember(hotel.id, existingUserReview?.stars) {
        mutableIntStateOf(existingUserReview?.stars ?: 5)
    }
    var comment by remember(hotel.id, existingUserReview?.comment) {
        mutableStateOf(existingUserReview?.comment ?: "")
    }

    val colors = BellisTheme.colors
    val goldLabelColor = colors.goldInk
    val primaryInk = colors.textPrimary
    val secondaryInk = colors.textSecondary
    val mutedInk = colors.textMuted
    val dividerColor = colors.border

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text("STUDENT FEEDBACK", style = MaterialTheme.typography.labelMedium, color = goldLabelColor)
                Text("Ratings & Reviews", style = MaterialTheme.typography.headlineMedium, color = primaryInk)
            }
            Surface(
                shape = CircleShape,
                color = colors.goldSoft,
                border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = goldLabelColor, modifier = Modifier.size(14.dp))
                    Text(
                        text = "${hotel.rating} (${hotel.reviewCount})",
                        style = MaterialTheme.typography.labelLarge,
                        color = goldLabelColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (isSignedIn) {
            val formContent: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (existingUserReview != null) "Update your rating" else "Rate ${hotel.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryInk
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..5).forEach { star ->
                            val filled = star <= selectedStars
                            IconButton(
                                onClick = { selectedStars = star },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("rate_star_$star")
                            ) {
                                Icon(
                                    imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "Rate $star stars",
                                    tint = if (filled) BellisGold else mutedInk,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$selectedStars / 5",
                            style = MaterialTheme.typography.labelLarge,
                            color = goldLabelColor
                        )
                    }

                    if (lightSurface) {
                        BellisLightTextField(
                            label = "Feedback (optional)",
                            value = comment,
                            onValueChange = { comment = it.take(240) },
                            placeholder = "Fast delivery, hot food, generous portions...",
                            leadingIcon = Icons.Filled.RateReview,
                            singleLine = false,
                            testTag = "review_comment_input"
                        )
                    } else {
                        BellisTextField(
                            label = "Feedback (optional)",
                            value = comment,
                            onValueChange = { comment = it.take(240) },
                            placeholder = "Fast delivery, hot food, generous portions...",
                            leadingIcon = Icons.Filled.RateReview,
                            singleLine = false,
                            testTag = "review_comment_input"
                        )
                    }

                    Button(
                        onClick = {
                            onSubmitReview(hotel.id, hotel.name, selectedStars, comment)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("submit_review_button")
                    ) {
                        Text(
                            text = if (existingUserReview != null) "Update Review" else "Post Rating",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = colors.border,
                content = formContent
            )
        } else {
            val authGateContent: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = goldLabelColor, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Account required to rate kitchens",
                                style = MaterialTheme.typography.titleMedium,
                                color = primaryInk
                            )
                            Text(
                                text = "Sign in to submit star ratings, post feedback, and earn +5 Bellis Points per completed delivery.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = secondaryInk
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenAuth,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, goldLabelColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("review_sign_in_button")
                    ) {
                        Text(
                            text = "Sign in to rate ${hotel.name}",
                            color = goldLabelColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = colors.surfaceElevated,
                borderColor = colors.border,
                content = authGateContent
            )
        }

        if (reviews.isEmpty()) {
            val emptyContent: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "No written reviews yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryInk
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Be the first student with an account to share feedback about ${hotel.name}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = mutedInk
                    )
                }
            }
            if (lightSurface) {
                LightProductCard(modifier = Modifier.fillMaxWidth(), content = emptyContent)
            } else {
                GlassCard(modifier = Modifier.fillMaxWidth(), content = emptyContent)
            }
        } else {
            val listContent: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    reviews.forEachIndexed { idx, review ->
                        val dateText = remember(review.createdAtMillis) {
                            SimpleDateFormat("MMM d", Locale.US).format(Date(review.createdAtMillis))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = review.reviewerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = primaryInk
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${review.stars}.0 ★",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = goldLabelColor
                                    )
                                    Text(
                                        text = "· $dateText",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = mutedInk
                                    )
                                }
                            }
                            if (review.comment.isNotBlank()) {
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = secondaryInk
                                )
                            }
                        }
                        if (idx < reviews.lastIndex) {
                            HorizontalDivider(color = dividerColor)
                        }
                    }
                }
            }
            if (lightSurface) {
                LightProductCard(modifier = Modifier.fillMaxWidth(), content = listContent)
            } else {
                GlassCard(modifier = Modifier.fillMaxWidth(), content = listContent)
            }
        }
    }
}
