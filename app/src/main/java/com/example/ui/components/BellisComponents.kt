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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PedalBike
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.RoomService
import androidx.compose.material.icons.filled.TwoWheeler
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
import coil.request.ImageRequest
import coil.size.Scale
import androidx.compose.ui.platform.LocalContext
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
import com.example.ui.theme.BellisCreamSurface
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisError
import com.example.ui.theme.BellisErrorInk
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGlassSurface
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisGoldInk
import com.example.ui.theme.BellisGoldSoft
import com.example.ui.theme.BellisInkMuted
import com.example.ui.theme.BellisInkPrimary
import com.example.ui.theme.BellisInkSecondary
import com.example.ui.theme.BellisMidnightNavy
import com.example.ui.theme.BellisMidnightSurface
import com.example.ui.theme.BellisProductBorder
import com.example.ui.theme.BellisProductCard
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import com.example.ui.theme.BellisTheme
import androidx.compose.ui.unit.sp

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = BellisTheme.colors.border,
    containerColor: Color = BellisTheme.colors.surface,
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
        tonalElevation = 1.dp,
        shadowElevation = if (BellisTheme.colors.isDark) 0.dp else 1.5.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun LightProductCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color = BellisTheme.colors.border,
    containerColor: Color = BellisTheme.colors.surface,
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
        shadowElevation = if (BellisTheme.colors.isDark) 1.dp else 2.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun BellisLogo(
    compact: Boolean = false,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bikeFloat")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3f,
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
                imageVector = Icons.Filled.TwoWheeler,
                contentDescription = "Bellis Trips Logo",
                tint = BellisDarkText,
                modifier = Modifier
                    .size(22.dp)
                    .offset(y = offsetY.dp)
            )
        }
        if (!compact) {
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = BellisTheme.colors.textPrimary, fontWeight = FontWeight.ExtraBold)) {
                            append("bellis")
                        }
                        withStyle(SpanStyle(color = BellisTheme.colors.goldInk, fontWeight = FontWeight.ExtraBold)) {
                            append("Trips")
                        }
                    },
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = BellisTheme.colors.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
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
    val colors = BellisTheme.colors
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
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = colors.textPrimary
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.goldInk
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MidnightPageHeader(
    eyebrow: String,
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = BellisTheme.colors
    Surface(
        color = colors.headerBg,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.border, CircleShape)
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                            tint = colors.textPrimary
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.goldInk,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (trailingContent != null) {
                    trailingContent()
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.border.copy(alpha = 0.7f))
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
    val colors = BellisTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f)),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BellisGold),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = BellisDarkText,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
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
    val context = LocalContext.current
    val modelData: Any = remember(coverKey, customImageUri) {
        if (!customImageUri.isNullOrBlank()) {
            Uri.parse(customImageUri)
        } else {
            when (coverKey) {
                "grill" -> R.drawable.img_grill_hotel
                "mess" -> R.drawable.img_campus_mess
                "scooter" -> R.drawable.img_delivery_scooter
                "brand" -> R.drawable.img_bellis_brand
                else -> R.drawable.img_food_hero
            }
        }
    }
    val request = remember(modelData, context) {
        ImageRequest.Builder(context)
            .data(modelData)
            .crossfade(320)
            .scale(Scale.FILL)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun MealPhotoImage(
    mealName: String,
    category: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val nameLower = remember(mealName) { mealName.lowercase() }
    val catLower = remember(category) { category.lowercase() }
    val drawableRes = remember(nameLower, catLower) {
        when {
            nameLower.contains("chips") ||
                nameLower.contains("fries") ||
                nameLower.contains("burger") ||
                nameLower.contains("chicken") ||
                nameLower.contains("kuku") ||
                nameLower.contains("wing") ||
                nameLower.contains("sausage") ||
                nameLower.contains("smokie") ||
                nameLower.contains("kebab") ||
                catLower.contains("fast food") -> R.drawable.img_meal_chips_chicken

            nameLower.contains("pilau") ||
                nameLower.contains("biryani") ||
                nameLower.contains("rice") ||
                catLower.contains("rice") -> R.drawable.img_meal_pilau_beef

            nameLower.contains("chapo") ||
                nameLower.contains("chapati") ||
                nameLower.contains("smocha") ||
                nameLower.contains("ndengu") ||
                nameLower.contains("bean") ||
                nameLower.contains("minji") ||
                nameLower.contains("kamande") ||
                nameLower.contains("githeri") ||
                nameLower.contains("karanga") ||
                catLower.contains("chapati") -> R.drawable.img_meal_chapati_stew

            nameLower.contains("ugali") ||
                nameLower.contains("nyama") ||
                nameLower.contains("beef") ||
                nameLower.contains("matumbo") ||
                nameLower.contains("omena") ||
                nameLower.contains("managu") ||
                nameLower.contains("sukuma") ||
                nameLower.contains("fish") ||
                nameLower.contains("fulu") ||
                catLower.contains("ugali") -> R.drawable.img_meal_ugali_nyama

            nameLower.contains("chai") ||
                nameLower.contains("tea") ||
                nameLower.contains("uji") ||
                nameLower.contains("mandazi") ||
                nameLower.contains("samosa") ||
                nameLower.contains("mayai") ||
                nameLower.contains("egg") ||
                nameLower.contains("scramble") ||
                nameLower.contains("milk") ||
                nameLower.contains("mala") ||
                nameLower.contains("soda") ||
                nameLower.contains("water") ||
                catLower.contains("breakfast") ||
                catLower.contains("drink") -> R.drawable.img_meal_breakfast_tea

            else -> R.drawable.img_food_hero
        }
    }
    val request = remember(drawableRes, context) {
        ImageRequest.Builder(context)
            .data(drawableRes)
            .crossfade(320)
            .scale(Scale.FILL)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

fun foodCategoryVectorIcon(category: String, itemName: String = ""): ImageVector {
    val catLower = category.lowercase()
    val nameLower = itemName.lowercase()
    return when {
        catLower == "all" || catLower == "all items" -> Icons.Filled.Restaurant
        catLower == "favorites" -> Icons.Filled.Favorite
        catLower == "errands" -> Icons.Filled.TwoWheeler
        catLower == "more" -> Icons.Filled.GridView
        catLower == "lunch" || catLower == "meals" -> Icons.Filled.RoomService
        catLower.contains("rice") || nameLower.contains("pilau") || nameLower.contains("rice") -> Icons.Filled.RiceBowl
        catLower.contains("ugali") || nameLower.contains("ugali") || nameLower.contains("nyama") || nameLower.contains("fish") -> Icons.Filled.Dining
        catLower.contains("chapati") || nameLower.contains("chapo") || nameLower.contains("chapati") || nameLower.contains("smocha") -> Icons.Filled.BakeryDining
        catLower.contains("fast food") || catLower == "snacks" || nameLower.contains("chips") || nameLower.contains("burger") || nameLower.contains("chicken") || nameLower.contains("samosa") -> Icons.Filled.Fastfood
        catLower.contains("breakfast") || nameLower.contains("chai") || nameLower.contains("tea") || nameLower.contains("mandazi") || nameLower.contains("egg") -> Icons.Filled.LocalCafe
        catLower.contains("drink") || nameLower.contains("soda") || nameLower.contains("water") || nameLower.contains("milk") || nameLower.contains("mala") || nameLower.contains("uji") -> Icons.Filled.LocalDrink
        catLower.contains("sides") -> Icons.Filled.RestaurantMenu
        else -> Icons.Filled.RestaurantMenu
    }
}

@Composable
fun ClassicMealSymbolBadge(
    mealName: String,
    category: String,
    featured: Boolean = false,
    modifier: Modifier = Modifier
) {
    val icon = remember(category, mealName) { foodCategoryVectorIcon(category, mealName) }
    val colors = BellisTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (featured) BellisGold else colors.goldSoft,
        border = BorderStroke(1.dp, if (featured) BellisGold else BellisGold.copy(alpha = 0.55f)),
        modifier = modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = mealName,
                tint = if (featured) BellisDarkText else colors.goldInk,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun BellisCategoryIconItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = BellisTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = if (selected) BellisGold else colors.surfaceElevated,
            border = BorderStroke(
                width = if (selected) 0.dp else 1.dp,
                color = if (selected) Color.Transparent else colors.border
            ),
            shadowElevation = if (selected) 2.dp else 0.dp,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) BellisDarkText else colors.goldInk,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (selected) colors.textPrimary else colors.textSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .width(if (selected) 24.dp else 0.dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(if (selected) BellisGold else Color.Transparent)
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
    isError: Boolean = false,
    errorMessage: String? = null,
    testTag: String = ""
) {
    val colors = BellisTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isError) colors.errorInk else colors.textSecondary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = colors.textMuted,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (isError) colors.errorInk else colors.goldInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            trailingIcon = trailingContent,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            singleLine = singleLine,
            isError = isError,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceElevated,
                unfocusedContainerColor = colors.surfaceSubtle,
                errorContainerColor = colors.errorInk.copy(alpha = 0.08f),
                focusedBorderColor = BellisGold,
                unfocusedBorderColor = colors.border,
                errorBorderColor = colors.errorInk,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                errorTextColor = colors.textPrimary,
                cursorColor = BellisGold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
        )
        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.errorInk,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}

@Composable
fun BellisLightTextField(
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
    isError: Boolean = false,
    errorMessage: String? = null,
    testTag: String = ""
) {
    BellisTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        leadingIcon = leadingIcon,
        trailingContent = trailingContent,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        singleLine = singleLine,
        isError = isError,
        errorMessage = errorMessage,
        testTag = testTag
    )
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BellisBlack, BellisGlassSurface, BellisBlack)
                )
            )
            .clickable(onClick = onContinue)
            .testTag("bellis_welcome_splash")
    ) {
        val compactHeight = maxHeight < 640.dp
        val mascotSize = if (compactHeight) 128.dp else 168.dp
        val haloSize = if (compactHeight) 166.dp else 214.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = if (compactHeight) 16.dp else 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(if (compactHeight) 4.dp else 16.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 12.dp else 18.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(haloSize)
                            .scale(haloScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        BellisGold.copy(alpha = 0.28f),
                                        BellisGold.copy(alpha = 0.08f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(mascotSize)
                            .offset(y = mascotFloat.dp)
                            .clip(RoundedCornerShape(if (compactHeight) 34.dp else 44.dp))
                            .border(2.5.dp, BellisGold.copy(alpha = 0.85f), RoundedCornerShape(if (compactHeight) 34.dp else 44.dp))
                            .background(BellisCard)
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
                        color = BellisGold,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-6).dp, y = (-4).dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = BellisDarkText, modifier = Modifier.size(12.dp))
                            Text(
                                text = if (profile.isSignedIn) "Missed you!" else "Hi there!",
                                style = MaterialTheme.typography.labelSmall,
                                color = BellisDarkText,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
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

                Spacer(modifier = Modifier.height(4.dp))

                // Smooth warm loader bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(BellisGlassBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(shimmerProgress)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(BellisGold, BellisGold.copy(alpha = 0.7f))))
                    )
                }

                if (profile.isSignedIn) {
                    Text(
                        text = "${profile.bellisPoints} Bellis Points ready · Tap anywhere to enter",
                        style = MaterialTheme.typography.labelMedium,
                        color = BellisGold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Text(
                text = "CAMPUS CARE & DELIVERY · TAP TO ENTER",
                style = MaterialTheme.typography.labelSmall,
                color = BellisTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
fun EmptyPlaceholderState(
    icon: ImageVector = Icons.Filled.Restaurant,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    lightSurface: Boolean = !BellisTheme.colors.isDark
) {
    val colors = BellisTheme.colors
    val content: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.goldInk,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textMuted,
                textAlign = TextAlign.Center
            )
        }
    }
    GlassCard(modifier = modifier.fillMaxWidth(), content = content)
}
