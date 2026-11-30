package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.components.BellisTextField
import com.example.ui.components.GlassCard
import com.example.ui.components.PageHeader
import com.example.ui.theme.BellisBlack
import com.example.ui.theme.BellisDarkText
import com.example.ui.theme.BellisGold
import com.example.ui.theme.BellisTextPrimary
import com.example.ui.theme.BellisTextSecondary
import com.example.ui.theme.BellisTheme

@Composable
fun MarketScreen(
    onBack: () -> Unit,
    onSubmitScoutRequest: (shop: String, itemRequest: String, budgetKsh: Int, notes: String) -> Unit
) {
    val colors = BellisTheme.colors
    var shop by remember { mutableStateOf("") }
    var request by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("500") }
    var notes by remember { mutableStateOf("") }
    var savedConfirmation by remember { mutableStateOf(false) }

    val suggestions = listOf(
        "Any nearby hotel" to "Pilau, burgers, pizza, breakfast",
        "Kihingo Fresh Stop" to "Milk, bread, snacks, drinks",
        "Student choice" to "Tell us what you are craving"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                eyebrow = "Beyond the directory",
                title = "Scout a Shop",
                onBack = onBack
            )
        }

        // Hero Banner with Campus Market Photography
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                borderColor = BellisGold.copy(alpha = 0.3f),
                containerColor = BellisBlack
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_campus_mess),
                        contentDescription = "Campus market and nearby kitchens",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        BellisBlack.copy(alpha = 0.94f),
                                        BellisBlack.copy(alpha = 0.82f),
                                        BellisBlack.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BellisGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MyLocation,
                                    contentDescription = null,
                                    tint = BellisDarkText
                                )
                            }
                            Text(
                                text = "THE OPEN CAMPUS MENU",
                                style = MaterialTheme.typography.labelMedium,
                                color = BellisGold
                            )
                        }
                        Text(
                            text = "If it exists nearby,\nwe can scout it.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = BellisTextPrimary
                        )
                        Text(
                            text = "Not on our menu? Tell us the shop, hotel, or craving. A Bellis runner checks availability, confirms the price, then brings it to your door.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BellisTextSecondary
                        )
                    }
                }
            }
        }

        // Quick Suggestion Cards
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                suggestions.forEach { (title, detail) ->
                    GlassCard(
                        onClick = { shop = title },
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scout_suggestion_$title")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.goldSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = colors.goldInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Text(detail, style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = colors.textMuted
                            )
                        }
                    }
                }
            }
        }

        // Request Form
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                cornerRadius = 28.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("BUILD A SCOUT REQUEST", style = MaterialTheme.typography.labelMedium, color = colors.goldInk)
                    Text("Give your runner the coordinates.", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)

                    BellisTextField(
                        label = "Shop or hotel",
                        value = shop,
                        onValueChange = { shop = it },
                        placeholder = "e.g. Java House, Kihingo kiosk",
                        testTag = "scout_shop_input"
                    )

                    BellisTextField(
                        label = "What should we find?",
                        value = request,
                        onValueChange = { request = it },
                        placeholder = "e.g. chicken shawarma + juice",
                        testTag = "scout_request_input"
                    )

                    BellisTextField(
                        label = "Estimated item budget (KES)",
                        value = budget,
                        onValueChange = { budget = it.filter(Char::isDigit) },
                        placeholder = "500",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        testTag = "scout_budget_input"
                    )

                    BellisTextField(
                        label = "Helpful directions",
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Brand, size, substitutions...",
                        leadingIcon = Icons.Filled.LocationOn,
                        testTag = "scout_notes_input"
                    )

                    Text(
                        text = "You only pay the confirmed item cost plus the normal delivery fee.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted
                    )

                    Button(
                        onClick = {
                            if (shop.isNotBlank() && request.isNotBlank()) {
                                onSubmitScoutRequest(
                                    shop.trim(),
                                    request.trim(),
                                    (budget.toIntOrNull() ?: 0).coerceAtLeast(0),
                                    notes.trim()
                                )
                                savedConfirmation = true
                                request = ""
                                notes = ""
                            }
                        },
                        enabled = shop.isNotBlank() && request.isNotBlank(),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BellisGold, contentColor = BellisDarkText),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("send_scout_request_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Send scout request",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }

                    if (savedConfirmation) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.successInk.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, colors.successInk.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Request added to your trip bag. We will confirm the shop and price before dispatch.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.successInk,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
