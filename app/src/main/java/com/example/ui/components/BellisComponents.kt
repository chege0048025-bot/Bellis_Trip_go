package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PedalBike
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import com.example.data.local.UserProfileEntity
import com.example.ui.theme.BellisBlack
import com.example.ui.theme.BellisCard
import com.example.ui.theme.BellisCardElevated
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisLime
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    borderColor: Color = BellisGlassBorder,
    containerColor: Color = BellisCard.copy(alpha = 0.85f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun BellisLogo(compact: Boolean = false, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "bikeFloat")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bikeFloatOffset"
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BellisGold),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PedalBike,
                contentDescription = "Bellis Trips Logo",
                tint = BellisPureBlack,
                modifier = Modifier
                    .size(22.dp)
                    .offset(y = offsetY.dp)
            )
        }
        if (!compact) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = BellisTextPrimary, fontWeight = FontWeight.ExtraBold)) {
                        append("bellis")
                    }
                    withStyle(SpanStyle(color = BellisGold, fontWeight = FontWeight.ExtraBold)) {
                        append(" trips")
                    }
                },
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
fun PageHeader(
    eyebrow: String,
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, BellisGlassBorder, CircleShape)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = BellisTextPrimary
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = BellisGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = BellisTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WelcomeBanner(
    text: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF191B10),
        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BellisGold),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = BellisPureBlack,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFFF7C2),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("dismiss_welcome_banner")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss welcome message",
                    tint = BellisTextSecondary
                )
            }
        }
    }
}

@Composable
fun HotelCoverImage(
    coverKey: String,
    customImageUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (!customImageUri.isNullOrBlank()) {
        AsyncImage(
            model = Uri.parse(customImageUri),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val drawableRes = when (coverKey) {
            "grill" -> R.drawable.img_grill_hotel
            "mess" -> R.drawable.img_campus_mess
            "scooter" -> R.drawable.img_delivery_scooter
            "brand" -> R.drawable.img_bellis_brand
            else -> R.drawable.img_food_hero
        }
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun BellisTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
    testTag: String = ""
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = BellisTextSecondary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = BellisTextMuted,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = BellisGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            trailingIcon = trailingContent,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            singleLine = singleLine,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.06f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.045f),
                focusedBorderColor = BellisGold,
                unfocusedBorderColor = BellisGlassBorder,
                focusedTextColor = BellisTextPrimary,
                unfocusedTextColor = BellisTextPrimary,
                cursorColor = BellisGold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
        )
    }
}

private val returningSweetGreetings = listOf(
    "Hey %s! Missed your smile — let’s get something warm & delicious headed your way.",
    "Welcome back, superstar %s! Take a deep breath, you’re doing amazing today.",
    "So sweet to see you back, %s! Your favorite Njoro kitchens are warm & ready for you.",
    "Look who’s back — %s! Keep shining on campus while we handle your cravings.",
    "Hello again, %s! Every study grind deserves delicious food and zero stress.",
    "Warmest hugs from Bellis, %s! Sit back, relax, and let us spoil you today.",
    "Hey %s, you matter to us! Ready to bring fresh meals right to your doorstep.",
    "Back for something tasty, %s? You work hard — let us treat you like royalty today.",
    "So glad you’re here, %s! Good vibes, hot meals, and speedy campus care await.",
    "Hey champ %s! Stay hydrated, stay brilliant, and let Bellis handle the rest.",
    "Welcome back home, %s! Our riders are ready whenever your tummy calls.",
    "Sparkle on, %s! Here’s to delicious bites and an unforgettable day on campus.",
    "Hey %s! Whether it’s pilau, chapo, or an errand — we’re always cheering for you.",
    "Sweet to have you back, %s! Zero hustle, maximum flavor — just how you like it.",
    "You’re one of a kind, %s! Tell us what you’re craving and we’ll make it magic."
)

@Composable
fun BellisSplashOverlay(
    profile: UserProfileEntity,
    profileReady: Boolean,
    greetingSeed: Int,
    onContinue: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splashChoreography")
    val mascotFloat by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotFloat"
    )
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloScale"
    )
    val shimmerProgress by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splashLoader"
    )

    val firstName = remember(profile.name, profile.email) {
        profile.name.trim()
            .substringBefore(' ')
            .ifBlank { profile.email.substringBefore('@').replace('.', ' ').substringBefore(' ') }
            .replaceFirstChar { it.uppercase() }
            .ifBlank { "Friend" }
    }

    val welcomeMessage = remember(profile.isSignedIn, firstName, greetingSeed) {
        if (profile.isSignedIn) {
            val idx = ((greetingSeed % returningSweetGreetings.size) + returningSweetGreetings.size) % returningSweetGreetings.size
            String.format(returningSweetGreetings[idx], firstName)
        } else {
            "Whether you’re conquering lectures or relaxing in your hostel, you deserve warm meals and effortless care every day."
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0D0A), Color(0xFF10130B), BellisPureBlack)
                )
            )
            .clickable(onClick = onContinue)
            .testTag("bellis_welcome_splash"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(214.dp)
                        .scale(haloScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    BellisGold.copy(alpha = 0.34f),
                                    BellisLime.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .offset(y = mascotFloat.dp)
                        .clip(RoundedCornerShape(44.dp))
                        .border(2.5.dp, BellisGold.copy(alpha = 0.85f), RoundedCornerShape(44.dp))
                        .background(Color(0xFF10130F))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_bellis_cartoon_welcome),
                        contentDescription = "Bellis Trips cartoon mascot welcoming you",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = BellisLime,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-6).dp, y = (-4).dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = BellisPureBlack, modifier = Modifier.size(12.dp))
                        Text(
                            text = if (profile.isSignedIn) "Missed you!" else "Hi there!",
                            style = MaterialTheme.typography.labelSmall,
                            color = BellisPureBlack
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = profileReady,
                enter = fadeIn(tween(350))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = BellisGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = if (profile.isSignedIn) {
                                "WELCOME BACK, ${firstName.uppercase()}"
                            } else {
                                "YOU ARE SPECIAL AT BELLIS TRIPS"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = BellisGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = if (profile.isSignedIn) {
                            "Ready for another treat, $firstName?"
                        } else {
                            "We deliver. You shine."
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = BellisTextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = welcomeMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = BellisTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("splash_greeting_message")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Smooth warm loader bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(shimmerProgress)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(BellisGold, BellisLime)))
                )
            }

            if (profile.isSignedIn) {
                Text(
                    text = "${profile.bellisPoints} Bellis Points ready · Tap anywhere to enter",
                    style = MaterialTheme.typography.labelMedium,
                    color = BellisLime
                )
            }
        }

        Text(
            text = "CAMPUS CARE & DELIVERY · TAP TO ENTER",
            style = MaterialTheme.typography.labelSmall,
            color = BellisTextMuted,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        )
    }
}

@Composable
fun EmptyPlaceholderState(
    icon: ImageVector = Icons.Filled.Restaurant,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BellisGold,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = BellisTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = BellisTextMuted
            )
        }
    }
}
