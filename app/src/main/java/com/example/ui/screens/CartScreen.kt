package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.domain.PaymentMethod
import com.example.domain.PricingEngine
import com.example.ui.CartPricingState
import com.example.ui.components.BellisLightTextField
import com.example.ui.components.ClassicMealSymbolBadge
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.LightProductCard
import com.example.ui.components.MidnightPageHeader
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisMidnightNavy
import com.example.ui.theme.BellisTheme
import com.example.ui.theme.BellisWhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    pricingState: CartPricingState,
    profile: UserProfileEntity,
    onBack: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onToggleRedeemRewards: (Boolean) -> Unit,
    onOpenAuth: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    onPlaceOrder: (PaymentMethod, String, String, String, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val colors = BellisTheme.colors
    var checkoutSheetOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        MidnightPageHeader(
            eyebrow = "${pricingState.count} item${if (pricingState.count == 1) "" else "s"} in your bag",
            title = "Trip Bag & Checkout",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cart Items List (Top priority for clear cart summary)
            item {
                if (pricingState.cart.isEmpty()) {
                    EmptyPlaceholderState(
                        icon = Icons.Filled.ShoppingBag,
                        title = "Your trip bag is empty",
                        subtitle = "Add food from a campus kitchen or schedule an errand to get moving.",
                        lightSurface = !colors.isDark,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                } else {
                    LightProductCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        pricingState.cart.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.type == "food") {
                                    ClassicMealSymbolBadge(
                                        mealName = item.name,
                                        category = "",
                                        featured = false,
                                        modifier = Modifier.size(54.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(BellisMidnightNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalShipping,
                                            contentDescription = "Errand item",
                                            tint = BellisGold,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = item.hotel ?: item.details ?: ""
                                    if (sub.isNotBlank()) {
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "KES ${item.priceKsh * item.qty}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = colors.goldInk,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .border(1.dp, colors.border, CircleShape)
                                        .background(colors.surfaceElevated)
                                        .padding(horizontal = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = { onUpdateQty(item.id, -1) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("cart_qty_minus_${item.id}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(colors.surface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        text = "${item.qty}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.width(20.dp)
                                    )
                                    IconButton(
                                        onClick = { onUpdateQty(item.id, 1) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("cart_qty_plus_${item.id}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(BellisGold),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = BellisDarkText, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                            if (index < pricingState.cart.lastIndex) {
                                HorizontalDivider(color = colors.border)
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceElevated)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total payable", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                                Text(
                                    text = "KES ${pricingState.grandTotalKsh}",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Button(
                                onClick = { checkoutSheetOpen = true },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_checkout_button")
                            ) {
                                Text(
                                    text = "Checkout →",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bellis Rewards Summary (Account-Gated)
            item {
                LightProductCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    borderColor = BellisGold.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Bellis Rewards", style = MaterialTheme.typography.titleMedium, color = colors.goldInk)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Delivery fee: KES ${pricingState.originalDeliveryFeeKsh} → KES ${pricingState.finalDeliveryFeeKsh}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                            Icon(
                                imageVector = if (profile.isSignedIn) Icons.Filled.Star else Icons.Filled.Lock,
                                contentDescription = "Bellis Points",
                                tint = colors.goldInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (!profile.isSignedIn) {
                            Text(
                                text = "Sign in with a student account to earn +5 Bellis Points when orders are delivered, claim your 40% first-order discount, and redeem 40 pts for free delivery.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textMuted
                            )
                            OutlinedButton(
                                onClick = onOpenAuth,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, colors.goldInk.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("cart_rewards_sign_in_button")
                            ) {
                                Text(
                                    text = "Sign in to unlock Bellis Rewards",
                                    color = colors.goldInk,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = "Balance: ${profile.bellisPoints} pts · +5 pts awarded after successful delivery",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textMuted
                            )
                            if (pricingState.firstOrderDiscountKsh > 0) {
                                Text(
                                    text = "40% first delivery discount applied: -KES ${pricingState.firstOrderDiscountKsh}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.goldInk
                                )
                            }
                            if (profile.bellisPoints >= 40) {
                                Surface(
                                    onClick = { onToggleRedeemRewards(!pricingState.redeemRewards) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceElevated,
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("redeem_rewards_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Redeem 40 Points for Free Delivery",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.textPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Checkbox(
                                            checked = pricingState.redeemRewards,
                                            onCheckedChange = onToggleRedeemRewards,
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = BellisGold,
                                                checkmarkColor = BellisDarkText
                                            )
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Earn ${40 - profile.bellisPoints} more points (${(40 - profile.bellisPoints + 4) / 5} deliveries) to unlock a free campus delivery.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textMuted
                                )
                            }
                            if (pricingState.rewardsDiscountKsh > 0) {
                                Text(
                                    text = "Rewards applied: -KES ${pricingState.rewardsDiscountKsh}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.goldInk
                                )
                            }
                        }
                    }
                }
            }

            // Order Breakdown Card
            item {
                LightProductCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "Food & errands subtotal",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            )
                            Text(
                                text = "KES ${pricingState.subtotalKsh}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "Delivery fee · location based",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            )
                            Text(
                                text = if (pricingState.cart.isEmpty()) "KES 0" else "KES ${pricingState.finalDeliveryFeeKsh}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.goldInk,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        HorizontalDivider(color = colors.border)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Order total", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                            Text(
                                text = "KES ${pricingState.grandTotalKsh}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Text(
                            text = "Change your drop-off spot on Home or Profile to update delivery fee.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textMuted
                        )
                    }
                }
            }

            // Supported Payments & Phone Support Cards
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LightProductCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Supported payments", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text(
                                text = stringResource(id = R.string.payment_methods_summary),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }

                    LightProductCard(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${PricingEngine.SUPPORT_PHONE}"))
                            try {
                                context.startActivity(dialIntent)
                            } catch (_: ActivityNotFoundException) {
                                onShowMessage("No phone app installed. Support: ${PricingEngine.SUPPORT_PHONE}")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_call_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Need help?", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Text("Support & order number", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(id = R.string.support_phone),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.goldInk
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colors.goldSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = "Call Bellis support", tint = colors.goldInk)
                            }
                        }
                    }
                }
            }
        }
    }

    if (checkoutSheetOpen) {
        CheckoutBottomSheet(
            pricingState = pricingState,
            profile = profile,
            onDismiss = { checkoutSheetOpen = false },
            onConfirmOrder = { paymentMethod, name, phone, location ->
                onPlaceOrder(paymentMethod, name, phone, location) { messageText ->
                    checkoutSheetOpen = false
                    launchWhatsAppOrder(
                        context = context,
                        businessPhone = PricingEngine.WHATSAPP_NUMBER,
                        messageText = messageText,
                        onMissingWhatsApp = onShowMessage
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutBottomSheet(
    pricingState: CartPricingState,
    profile: UserProfileEntity,
    onDismiss: () -> Unit,
    onConfirmOrder: (PaymentMethod, String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = BellisTheme.colors
    var selectedPayment by remember { mutableStateOf(PaymentMethod.MPESA) }
    var customerName by remember(profile.name) { mutableStateOf(profile.name) }
    var customerPhone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var deliveryLocation by remember(profile.defaultLocation) { mutableStateOf(profile.defaultLocation) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }

    val primaryPaymentGrid = remember {
        listOf(
            PaymentMethod.MPESA,
            PaymentMethod.EQUITY,
            PaymentMethod.AIRTEL,
            PaymentMethod.TKASH
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Sheet Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "ALMOST THERE",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.goldInk,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "Choose payment & confirm",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
            }

            // Scrollable Form Fields & Payment Options
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BellisLightTextField(
                    label = "Your name",
                    value = customerName,
                    onValueChange = {
                        customerName = it
                        if (nameError != null) nameError = null
                    },
                    placeholder = "Alex Kim",
                    leadingIcon = Icons.Filled.Person,
                    isError = nameError != null,
                    errorMessage = nameError,
                    testTag = "checkout_name_input"
                )

                BellisLightTextField(
                    label = "Phone number",
                    value = customerPhone,
                    onValueChange = {
                        customerPhone = it
                        if (phoneError != null) phoneError = null
                    },
                    placeholder = "07XX XXX XXX",
                    leadingIcon = Icons.Filled.Phone,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = phoneError != null,
                    errorMessage = phoneError,
                    testTag = "checkout_phone_input"
                )

                BellisLightTextField(
                    label = "Delivery location (Hostel / Gate / Room)",
                    value = deliveryLocation,
                    onValueChange = {
                        deliveryLocation = it
                        if (locationError != null) locationError = null
                    },
                    placeholder = "e.g. Hostel J, Room 14 / Main Gate",
                    leadingIcon = Icons.Filled.LocationOn,
                    isError = locationError != null,
                    errorMessage = locationError,
                    testTag = "checkout_location_input"
                )

                Text(
                    text = "Payment method",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Compact 2x2 Radio Cards Grid for M-PESA, Equity, Airtel, T-Kash
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    primaryPaymentGrid.chunked(2).forEach { rowMethods ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowMethods.forEach { method ->
                                val selected = selectedPayment == method
                                PaymentMethodRadioCard(
                                    method = method,
                                    selected = selected,
                                    onClick = { selectedPayment = method },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    PaymentMethodRadioCard(
                        method = PaymentMethod.CASH,
                        selected = selectedPayment == PaymentMethod.CASH,
                        onClick = { selectedPayment = PaymentMethod.CASH },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Sticky Bottom Action Bar
            Surface(
                color = colors.surfaceElevated,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = colors.border)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            ) {
                                Text(
                                    text = "Total Amount",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Subtotal KES ${pricingState.subtotalKsh} + Delivery KES ${pricingState.finalDeliveryFeeKsh}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "KES ${pricingState.grandTotalKsh}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Button(
                            onClick = {
                                val trimmedName = customerName.trim()
                                val trimmedPhone = customerPhone.trim()
                                val phoneDigits = trimmedPhone.filter { it.isDigit() }
                                val trimmedLocation = deliveryLocation.trim()

                                nameError = if (trimmedName.isBlank()) {
                                    "Please enter your name."
                                } else null

                                phoneError = when {
                                    trimmedPhone.isBlank() -> "Please enter your phone number."
                                    phoneDigits.length < 9 -> "Enter a valid phone number (at least 9 digits)."
                                    else -> null
                                }

                                locationError = if (trimmedLocation.isBlank()) {
                                    "Please enter your hostel, gate, or room."
                                } else null

                                if (nameError == null && phoneError == null && locationError == null) {
                                    onConfirmOrder(
                                        selectedPayment,
                                        trimmedName,
                                        trimmedPhone,
                                        trimmedLocation
                                    )
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BellisWhatsAppGreen,
                                contentColor = BellisDarkText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("send_whatsapp_order_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Confirm & Send via WhatsApp",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodRadioCard(
    method: PaymentMethod,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BellisTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.goldSoft else colors.surfaceElevated,
        border = BorderStroke(1.dp, if (selected) BellisGold else colors.border),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("payment_option_${method.name}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colors.goldInk,
                    unselectedColor = colors.textMuted
                ),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = method.label,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) colors.goldInk else colors.textPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

fun launchWhatsAppOrder(
    context: Context,
    businessPhone: String = PricingEngine.WHATSAPP_NUMBER,
    messageText: String,
    onMissingWhatsApp: ((String) -> Unit)? = null
) {
    val cleanPhone = businessPhone.filter { it.isDigit() }
    val encodedText = Uri.encode(messageText)
    val intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://wa.me/$cleanPhone?text=$encodedText")
    )
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        val errorMessage = "WhatsApp is not installed on this device"
        if (onMissingWhatsApp != null) {
            onMissingWhatsApp(errorMessage)
        } else {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
        }
    }
}
