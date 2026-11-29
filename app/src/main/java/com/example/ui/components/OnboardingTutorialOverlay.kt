package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BellisBlack
import com.example.ui.theme.BellisCard
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisSuccess
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import kotlinx.coroutines.launch

private data class OnboardingStep(
    val badge: String,
    val title: String,
    val body: String,
    val highlightChip: String,
    val icon: ImageVector,
    val accent: Color
)

private val onboardingSteps = listOf(
    OnboardingStep(
        badge = "STEP 1 · ORDER FOOD FAST",
        title = "Browse Njoro kitchens,\neven offline.",
        body = "Search menus from real Egerton & Njoro hotels by dish or price. Menus stay cached locally so slow campus Wi-Fi never slows down your cravings.",
        highlightChip = "Offline menu cache built in",
        icon = Icons.Filled.Restaurant,
        accent = BellisGold
    ),
    OnboardingStep(
        badge = "STEP 2 · ORDER HISTORY & POINTS",
        title = "Track every trip &\nearn +5 pts.",
        body = "Visit Order History anytime to view past hotel deliveries, dates, and live statuses, or reorder in one tap. Every delivered order adds +5 Bellis Points (40 pts = free delivery!).",
        highlightChip = "40% OFF 1st delivery + Order History log",
        icon = Icons.Filled.History,
        accent = BellisGold
    ),
    OnboardingStep(
        badge = "STEP 3 · REFERRAL SYSTEM",
        title = "Invite friends,\nearn +15 bonus pts.",
        body = "Share your unique referral code from your Profile via WhatsApp. Friends get +5 welcome points on signup and you automatically unlock +15 points after their first delivery!",
        highlightChip = "+15 pts per friend · +5 pts for them",
        icon = Icons.Filled.CardGiftcard,
        accent = BellisGold
    ),
    OnboardingStep(
        badge = "STEP 4 · ERRANDS & ACCOUNT CARE",
        title = "Campus errands &\nsafe account access.",
        body = "Move parcels, books, or scout any shop with transparent upfront pricing. Set your 2 security questions at signup so recovering your password is always effortless.",
        highlightChip = "Errands · Shop Scout · Security Q&A",
        icon = Icons.Filled.LocalShipping,
        accent = BellisGold
    )
)

@Composable
fun OnboardingTutorialOverlay(
    onComplete: () -> Unit,
    onJumpToOrderHistory: () -> Unit,
    onJumpToProfileReferrals: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingSteps.size })
    val scope = rememberCoroutineScope()
    val currentStep = onboardingSteps[pagerState.currentPage]
    val isLastPage = pagerState.currentPage == onboardingSteps.lastIndex

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BellisBlack.copy(alpha = 0.9f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {} // Consume backdrop taps so background controls aren't triggered accidentally
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("onboarding_tutorial_overlay"),
        contentAlignment = Alignment.Center
    ) {
        val compactHeight = maxHeight < 620.dp
        val iconBoxSize = if (compactHeight) 72.dp else 92.dp
        val iconSize = if (compactHeight) 34.dp else 44.dp

        GlassCard(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth(),
            cornerRadius = 26.dp,
            borderColor = currentStep.accent.copy(alpha = 0.45f),
            containerColor = BellisCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(if (compactHeight) 16.dp else 22.dp),
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 12.dp else 16.dp)
            ) {
                // Header row with tour pill and Skip button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = currentStep.accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, currentStep.accent.copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = "QUICK TOUR · ${pagerState.currentPage + 1}/${onboardingSteps.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = currentStep.accent,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = "Skip tour",
                            color = BellisTextMuted,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Pager content
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val step = onboardingSteps[page]
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 10.dp else 14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(iconBoxSize)
                                .clip(RoundedCornerShape(if (compactHeight) 22.dp else 28.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            step.accent.copy(alpha = 0.25f),
                                            step.accent.copy(alpha = 0.08f)
                                        )
                                    )
                                )
                                .border(
                                    1.5.dp,
                                    step.accent.copy(alpha = 0.55f),
                                    RoundedCornerShape(if (compactHeight) 22.dp else 28.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = step.title,
                                tint = step.accent,
                                modifier = Modifier.size(iconSize)
                            )
                        }

                        Text(
                            text = step.badge,
                            style = MaterialTheme.typography.labelMedium,
                            color = step.accent,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = step.title,
                            style = if (compactHeight) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                            color = BellisTextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = step.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BellisCardElevated,
                            border = BorderStroke(1.dp, step.accent.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = step.accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = step.highlightChip,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BellisTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Direct feature shortcut on Order History & Referral slides
                        when (page) {
                            1 -> {
                                OutlinedButton(
                                    onClick = onJumpToOrderHistory,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("onboarding_open_history_shortcut")
                                ) {
                                    Icon(Icons.Filled.History, contentDescription = null, tint = BellisGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Preview Order History",
                                        color = BellisGold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            2 -> {
                                OutlinedButton(
                                    onClick = onJumpToProfileReferrals,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("onboarding_open_referrals_shortcut")
                                ) {
                                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = BellisGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Go to Invite & Referrals",
                                        color = BellisGold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            3 -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = BellisSuccess, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "Shown once · Welcome to Bellis Trips",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BellisTextMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Animated step indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(onboardingSteps.size) { index ->
                        val active = index == pagerState.currentPage
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 24.dp else 8.dp,
                            animationSpec = spring(),
                            label = "onboardingDotWidth"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) currentStep.accent else BellisGlassBorder,
                            label = "onboardingDotColor"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                // Bottom navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pagerState.currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
                                }
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BellisGlassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("onboarding_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous step", tint = BellisTextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }

                    Button(
                        onClick = {
                            if (isLastPage) {
                                onComplete()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = currentStep.accent,
                            contentColor = BellisDarkText
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_next_button")
                    ) {
                        Text(
                            text = if (isLastPage) "Get Started" else "Next",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                        if (!isLastPage) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
