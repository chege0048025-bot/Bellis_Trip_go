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
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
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
    modifier: Modifier = Modifier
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
                Text("STUDENT FEEDBACK", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Text("Ratings & Reviews", style = MaterialTheme.typography.headlineMedium, color = BellisTextPrimary)
            }
            Surface(
                shape = CircleShape,
                color = BellisGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = BellisGold, modifier = Modifier.size(14.dp))
                    Text(
                        text = "${hotel.rating} (${hotel.reviewCount})",
                        style = MaterialTheme.typography.labelLarge,
                        color = BellisGold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (isSignedIn) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = BellisGold.copy(alpha = 0.25f)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (existingUserReview != null) "Update your rating" else "Rate ${hotel.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = BellisTextPrimary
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
                                    tint = if (filled) BellisGold else BellisTextMuted,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$selectedStars / 5",
                            style = MaterialTheme.typography.labelLarge,
                            color = BellisGold
                        )
                    }

                    BellisTextField(
                        label = "Feedback (optional)",
                        value = comment,
                        onValueChange = { comment = it.take(240) },
                        placeholder = "Fast delivery, hot food, generous portions...",
                        leadingIcon = Icons.Filled.RateReview,
                        singleLine = false,
                        testTag = "review_comment_input"
                    )

                    Button(
                        onClick = {
                            onSubmitReview(hotel.id, hotel.name, selectedStars, comment)
                        },
                        shape = RoundedCornerShape(16.dp),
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
        } else {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = BellisGold.copy(alpha = 0.25f),
                containerColor = BellisCardElevated
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = BellisGold, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Account required to rate kitchens",
                                style = MaterialTheme.typography.titleMedium,
                                color = BellisTextPrimary
                            )
                            Text(
                                text = "Sign in to submit star ratings, post feedback, and earn +5 Bellis Points per completed delivery.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextSecondary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenAuth,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("review_sign_in_button")
                    ) {
                        Text(
                            text = "Sign in to rate ${hotel.name}",
                            color = BellisGold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (reviews.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "No written reviews yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = BellisTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Be the first student with an account to share feedback about ${hotel.name}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisTextMuted
                    )
                }
            }
        } else {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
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
                                    color = BellisTextPrimary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${review.stars}.0 ★",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BellisGold
                                    )
                                    Text(
                                        text = "· $dateText",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BellisTextMuted
                                    )
                                }
                            }
                            if (review.comment.isNotBlank()) {
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BellisTextSecondary
                                )
                            }
                        }
                        if (idx < reviews.lastIndex) {
                            HorizontalDivider(color = BellisGlassBorder)
                        }
                    }
                }
            }
        }
    }
}
