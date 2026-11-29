package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ReferralEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisSuccess
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

@Composable
fun ReferralInviteCard(
    profile: UserProfileEntity,
    referrals: List<ReferralEntity>,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copiedCode by remember { mutableStateOf(false) }

    val completedReferrals = maxOf(profile.referralCount, referrals.count { it.status == "completed" })
    val totalBonusPts = maxOf(
        profile.referralBonusEarned,
        referrals.filter { it.status == "completed" }.sumOf { it.bonusPoints }
    )

    GlassCard(
        borderColor = BellisGold.copy(alpha = 0.35f),
        modifier = modifier
            .fillMaxWidth()
            .testTag("referral_program_card")
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BellisGold.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = BellisGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("INVITE FRIENDS · +15 PTS EACH", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                    Text("Campus Referral Rewards", style = MaterialTheme.typography.titleLarge, color = BellisTextPrimary)
                }
            }

            Text(
                text = "Invite fellow Egerton students to sign up with your code. When they place and receive their 1st order, they get +5 welcome pts and you earn +15 Bellis Points!",
                style = MaterialTheme.typography.bodyMedium,
                color = BellisTextSecondary
            )

            if (!profile.isSignedIn) {
                Button(
                    onClick = onOpenAuth,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("referral_sign_in_button")
                ) {
                    Text(
                        text = "Sign in to unlock your invite code",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                val inviteCode = profile.referralCode.ifBlank { "BELLIS-CAMPUS" }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BellisGold.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("YOUR INVITE CODE", style = MaterialTheme.typography.labelSmall, color = BellisGold, maxLines = 1, softWrap = false)
                            Text(
                                text = inviteCode,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = BellisTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("my_referral_code_text")
                            )
                        }
                        Surface(
                            onClick = {
                                clipboard.setText(AnnotatedString(inviteCode))
                                copiedCode = true
                            },
                            shape = CircleShape,
                            color = if (copiedCode) BellisSuccess else BellisGold,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("copy_referral_code_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy invite code", tint = BellisDarkText, modifier = Modifier.size(15.dp))
                                Text(
                                    text = if (copiedCode) "Copied!" else "Copy",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BellisDarkText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BellisCardElevated,
                        border = BorderStroke(1.dp, BellisGlassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${referrals.size}", style = MaterialTheme.typography.titleLarge, color = BellisTextPrimary, maxLines = 1, softWrap = false)
                            Text("Signed up", style = MaterialTheme.typography.labelSmall, color = BellisTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BellisCardElevated,
                        border = BorderStroke(1.dp, BellisGlassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("$completedReferrals", style = MaterialTheme.typography.titleLarge, color = BellisGold, maxLines = 1, softWrap = false)
                            Text("1st orders", style = MaterialTheme.typography.labelSmall, color = BellisTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BellisCardElevated,
                        border = BorderStroke(1.dp, BellisGlassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("+$totalBonusPts", style = MaterialTheme.typography.titleLarge, color = BellisSuccess, maxLines = 1, softWrap = false)
                            Text("Bonus pts", style = MaterialTheme.typography.labelSmall, color = BellisTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val shareText = "Hungry on campus? Order fast on Bellis Trips across Egerton! Sign up using my referral code $inviteCode and get +5 bonus points after your first delivered order."
                        val waIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/?text=${Uri.encode(shareText)}")
                        )
                        try {
                            context.startActivity(waIntent)
                        } catch (_: ActivityNotFoundException) {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Share Bellis Trips Invite"))
                            }
                        }
                    },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, BellisGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("share_referral_code_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = BellisGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share Invite via WhatsApp",
                        color = BellisGold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (referrals.isNotEmpty()) {
                    HorizontalDivider(color = BellisGlassBorder)
                    Text("YOUR REFERRALS", style = MaterialTheme.typography.labelSmall, color = BellisTextMuted)
                    referrals.take(5).forEach { entry ->
                        val completed = entry.status == "completed"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.invitedName.ifBlank { entry.invitedEmail.substringBefore('@') },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BellisTextPrimary
                                )
                                Text(
                                    text = entry.invitedEmail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BellisTextMuted
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (completed) BellisSuccess.copy(alpha = 0.16f) else BellisGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (completed) "+${entry.bonusPoints} PTS EARNED" else "PENDING 1ST ORDER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (completed) BellisSuccess else BellisGold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
