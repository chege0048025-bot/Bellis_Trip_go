package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.domain.PaymentMethod
import com.example.domain.PricingEngine
import com.example.ui.CartPricingState
import com.example.ui.components.BellisTextField
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.GlassCard
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisError
import com.example.ui.theme.BellisGlassBorder
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisLime
import com.example.ui.theme.BellisPureBlack
import com.example.ui.theme.BellisTextMuted
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    pricingState: CartPricingState,
    profile: UserProfileEntity,
    onBack: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onToggleRedeemRewards: (Boolean) -> Unit,
    onOpenAuth: () -> Unit,
    onPlaceOrder: (PaymentMethod, String, String, String, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var checkoutSheetOpen by remember { mutableStateOf(false) }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.MPESA) }
    var customerName by remember(profile.name) { mutableStateOf(profile.name) }
    var customerPhone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var deliveryLocation by remember(profile.defaultLocation) { mutableStateOf(profile.defaultLocation) }
    var checkoutError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                eyebrow = "${pricingState.count} item${if (pricingState.count == 1) "" else "s"} in your bag",
                title = "Checkout",
                onBack = onBack
            )
        }

        // Bellis Rewards Summary (Account-Gated)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                borderColor = BellisGold.copy(alpha = 0.25f)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bellis Rewards", style = MaterialTheme.typography.titleMedium, color = BellisGold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Delivery fee: KES ${pricingState.originalDeliveryFeeKsh} → KES ${pricingState.finalDeliveryFeeKsh}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextSecondary
                            )
                        }
                        Icon(
                            imageVector = if (profile.isSignedIn) Icons.Filled.Star else Icons.Filled.Lock,
                            contentDescription = "Bellis Points",
                            tint = BellisGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    if (!profile.isSignedIn) {
                        Text(
                            text = "Sign in with a student account to earn +5 Bellis Points when orders are delivered, claim your 40% first-order discount, and redeem 40 pts for free delivery.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextMuted
                        )
                        OutlinedButton(
                            onClick = onOpenAuth,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BellisGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("cart_rewards_sign_in_button")
                        ) {
                            Text("Sign in to unlock Bellis Rewards", color = BellisGold)
                        }
                    } else {
                        Text(
                            text = "Balance: ${profile.bellisPoints} pts · +5 pts awarded after successful delivery",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextMuted
                        )
                        if (pricingState.firstOrderDiscountKsh > 0) {
                            Text(
                                text = "40% first delivery discount applied: -KES ${pricingState.firstOrderDiscountKsh}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BellisGold
                            )
                        }
                        if (profile.bellisPoints >= 40) {
                            Surface(
                                onClick = { onToggleRedeemRewards(!pricingState.redeemRewards) },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(1.dp, BellisGlassBorder),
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
                                        color = BellisTextPrimary
                                    )
                                    Checkbox(
                                        checked = pricingState.redeemRewards,
                                        onCheckedChange = onToggleRedeemRewards,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = BellisGold,
                                            checkmarkColor = BellisPureBlack
                                        )
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Earn ${40 - profile.bellisPoints} more points (${(40 - profile.bellisPoints + 4) / 5} deliveries) to unlock a free campus delivery.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BellisTextMuted
                            )
                        }
                        if (pricingState.rewardsDiscountKsh > 0) {
                            Text(
                                text = "Rewards applied: -KES ${pricingState.rewardsDiscountKsh}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BellisLime
                            )
                        }
                    }
                }
            }
        }

        // Order Breakdown Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                borderColor = BellisGold.copy(alpha = 0.25f),
                containerColor = BellisGold.copy(alpha = 0.06f)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Food & errands subtotal", style = MaterialTheme.typography.bodyLarge, color = BellisTextSecondary)
                        Text("KES ${pricingState.subtotalKsh}", style = MaterialTheme.typography.labelLarge, color = BellisTextPrimary)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Delivery fee · location based", style = MaterialTheme.typography.bodyLarge, color = BellisTextSecondary)
                        Text(
                            text = if (pricingState.cart.isEmpty()) "KES 0" else "KES ${pricingState.finalDeliveryFeeKsh}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BellisGold
                        )
                    }
                    HorizontalDivider(color = BellisGlassBorder)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Order total", style = MaterialTheme.typography.titleLarge, color = BellisTextPrimary)
                        Text("KES ${pricingState.grandTotalKsh}", style = MaterialTheme.typography.headlineMedium, color = BellisGold)
                    }
                    Text(
                        text = "Change your drop-off spot on Home or Profile to update delivery fee.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisTextMuted
                    )
                }
            }
        }

        // Cart Items List
        item {
            if (pricingState.cart.isEmpty()) {
                EmptyPlaceholderState(
                    icon = Icons.Filled.ShoppingBag,
                    title = "Your trip bag is empty",
                    subtitle = "Add food or an errand to get moving.",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            } else {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    pricingState.cart.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium, color = BellisTextPrimary)
                                val sub = item.hotel ?: item.details ?: ""
                                if (sub.isNotBlank()) {
                                    Text(sub, style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("KES ${item.priceKsh * item.qty}", style = MaterialTheme.typography.labelLarge, color = BellisGold)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .border(1.dp, BellisGlassBorder, CircleShape)
                                    .padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = { onUpdateQty(item.id, -1) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.1f))
                                        .testTag("cart_qty_minus_${item.id}")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = BellisTextPrimary, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = "${item.qty}",
                                    style = MaterialTheme.typography.labelLarge,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(20.dp)
                                )
                                IconButton(
                                    onClick = { onUpdateQty(item.id, 1) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(BellisGold)
                                        .testTag("cart_qty_plus_${item.id}")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = BellisPureBlack, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        if (index < pricingState.cart.lastIndex) {
                            HorizontalDivider(color = BellisGlassBorder)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.03f))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", style = MaterialTheme.typography.titleLarge)
                            Text("KES ${pricingState.grandTotalKsh}", style = MaterialTheme.typography.headlineMedium, color = BellisGold)
                        }
                        Button(
                            onClick = { checkoutSheetOpen = true },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("open_checkout_button")
                        ) {
                            Text(
                                text = "Checkout",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Supported Payments & Phone Support Cards
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Supported payments", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(id = R.string.payment_methods_summary),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextSecondary
                        )
                    }
                }

                GlassCard(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${PricingEngine.SUPPORT_PHONE}"))
                        context.startActivity(dialIntent)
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
                            Text("Need help?", style = MaterialTheme.typography.titleMedium)
                            Text("Support & order number", style = MaterialTheme.typography.bodyMedium, color = BellisTextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(id = R.string.support_phone),
                                style = MaterialTheme.typography.titleMedium,
                                color = BellisGold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BellisGold.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Call Bellis support", tint = BellisGold)
                        }
                    }
                }
            }
        }
    }

    if (checkoutSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { checkoutSheetOpen = false },
            containerColor = Color(0xFF111311),
            contentColor = BellisTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ALMOST THERE", style = MaterialTheme.typography.labelMedium, color = BellisGold)
                Text("Choose payment & confirm", style = MaterialTheme.typography.headlineMedium)

                BellisTextField(
                    label = "Your name",
                    value = customerName,
                    onValueChange = { customerName = it },
                    placeholder = "Alex Kim",
                    leadingIcon = Icons.Filled.Person,
                    testTag = "checkout_name_input"
                )
                BellisTextField(
                    label = "Phone number",
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    placeholder = "07XX XXX XXX",
                    leadingIcon = Icons.Filled.Phone,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    testTag = "checkout_phone_input"
                )
                BellisTextField(
                    label = "Delivery location",
                    value = deliveryLocation,
                    onValueChange = { deliveryLocation = it },
                    placeholder = "Hostel / gate / room",
                    leadingIcon = Icons.Filled.LocationOn,
                    testTag = "checkout_location_input"
                )

                Text("Payment method", style = MaterialTheme.typography.labelLarge, color = BellisTextSecondary)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentMethod.entries.forEach { method ->
                        val selected = selectedPayment == method
                        Surface(
                            onClick = { selectedPayment = method },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) BellisGold.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f),
                            border = BorderStroke(1.dp, if (selected) BellisGold else BellisGlassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("payment_option_${method.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(method.label, style = MaterialTheme.typography.titleMedium)
                                if (selected) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Selected", style = MaterialTheme.typography.labelLarge, color = BellisGold)
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BellisGold, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = BellisGlassBorder)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", style = MaterialTheme.typography.titleLarge)
                    Text("KES ${pricingState.grandTotalKsh}", style = MaterialTheme.typography.headlineMedium, color = BellisGold)
                }

                if (checkoutError != null) {
                    Text(
                        text = checkoutError.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BellisError
                    )
                }

                Button(
                    onClick = {
                        when {
                            customerPhone.trim().length < 9 -> {
                                checkoutError = "Enter a valid phone number so our runner can reach you."
                            }
                            deliveryLocation.isBlank() -> {
                                checkoutError = "Enter your hostel, gate, or delivery location."
                            }
                            else -> {
                                checkoutError = null
                                onPlaceOrder(
                                    selectedPayment,
                                    customerName.ifBlank { "Bellis Student" },
                                    customerPhone.trim(),
                                    deliveryLocation.trim()
                                ) { messageText ->
                                    checkoutSheetOpen = false
                                    val encoded = Uri.encode(messageText)
                                    val waUri = Uri.parse("https://wa.me/${PricingEngine.WHATSAPP_NUMBER}?text=$encoded")
                                    val intent = Intent(Intent.ACTION_VIEW, waUri)
                                    runCatching { context.startActivity(intent) }.onFailure {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, messageText)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Send Bellis Trips Order"))
                                    }
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisPureBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("send_whatsapp_order_button")
                ) {
                    Text(
                        text = "Send order on WhatsApp",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}
