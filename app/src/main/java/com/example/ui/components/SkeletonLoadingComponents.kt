package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BellisTheme

@Composable
fun rememberBellisShimmerBrush(): Brush {
    val shimmerColors = BellisTheme.colors.shimmerColors
    val transition = rememberInfiniteTransition(label = "bellisSkeletonShimmer")
    val translate by transition.animateFloat(
        initialValue = -320f,
        targetValue = 1100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "skeletonShimmerTranslate"
    )
    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(x = translate - 280f, y = 0f),
        end = Offset(x = translate + 280f, y = 260f)
    )
}

@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    val brush = rememberBellisShimmerBrush()
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun HomeCatalogSkeletonSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_catalog_skeleton"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SkeletonBlock(modifier = Modifier.width(120.dp).height(12.dp), shape = CircleShape)
            SkeletonBlock(modifier = Modifier.width(190.dp).height(24.dp), shape = RoundedCornerShape(8.dp))
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(3) {
                GlassCard(
                    modifier = Modifier.width(236.dp),
                    cornerRadius = 26.dp
                ) {
                    SkeletonBlock(
                        modifier = Modifier.fillMaxWidth().height(126.dp),
                        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                    )
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.75f).height(18.dp))
                        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.55f).height(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun FoodDirectorySkeletonList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("food_directory_skeleton"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(3) {
                SkeletonBlock(
                    modifier = Modifier.width(248.dp).height(142.dp),
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(4) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SkeletonBlock(
                            modifier = Modifier.size(82.dp),
                            shape = RoundedCornerShape(18.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.72f).height(18.dp))
                            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.52f).height(14.dp))
                            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.64f).height(13.dp))
                        }
                        SkeletonBlock(modifier = Modifier.size(34.dp), shape = CircleShape)
                    }
                }
            }
        }
    }
}

@Composable
fun OrderHistorySkeletonList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("order_history_skeleton"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(3) {
                GlassCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SkeletonBlock(modifier = Modifier.width(56.dp).height(10.dp), shape = CircleShape)
                        SkeletonBlock(modifier = Modifier.width(42.dp).height(24.dp), shape = RoundedCornerShape(8.dp))
                    }
                }
            }
        }

        repeat(3) {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkeletonBlock(modifier = Modifier.width(150.dp).height(18.dp))
                        SkeletonBlock(modifier = Modifier.width(74.dp).height(24.dp), shape = CircleShape)
                    }
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.55f).height(14.dp))
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.85f).height(16.dp))
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(14.dp))
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BellisTheme.colors.border)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkeletonBlock(modifier = Modifier.width(92.dp).height(22.dp))
                        SkeletonBlock(modifier = Modifier.width(104.dp).height(36.dp), shape = CircleShape)
                    }
                }
            }
        }
    }
}

@Composable
fun TripRequestsSkeletonList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("trip_requests_skeleton"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(2) {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkeletonBlock(modifier = Modifier.width(120.dp).height(16.dp))
                        SkeletonBlock(modifier = Modifier.width(76.dp).height(22.dp), shape = CircleShape)
                    }
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.88f).height(18.dp))
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.62f).height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SkeletonBlock(modifier = Modifier.weight(1f).height(38.dp), shape = CircleShape)
                        SkeletonBlock(modifier = Modifier.width(44.dp).height(38.dp), shape = CircleShape)
                    }
                }
            }
        }
    }
}

@Composable
fun HotelDetailSkeletonScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("hotel_detail_skeleton"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SkeletonBlock(
            modifier = Modifier.fillMaxWidth().height(190.dp),
            shape = RoundedCornerShape(26.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) {
                SkeletonBlock(modifier = Modifier.width(82.dp).height(34.dp), shape = CircleShape)
            }
        }
        repeat(4) {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(18.dp))
                        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.9f).height(14.dp))
                        SkeletonBlock(modifier = Modifier.width(72.dp).height(16.dp))
                    }
                    SkeletonBlock(modifier = Modifier.width(74.dp).height(38.dp), shape = CircleShape)
                }
            }
        }
    }
}

@Composable
fun rememberBellisLightShimmerBrush(): Brush = rememberBellisShimmerBrush()

@Composable
fun LightSkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    val brush = rememberBellisLightShimmerBrush()
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun LightHomeCatalogSkeletonSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_catalog_skeleton"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LightSkeletonBlock(modifier = Modifier.width(120.dp).height(12.dp), shape = CircleShape)
            LightSkeletonBlock(modifier = Modifier.width(190.dp).height(24.dp), shape = RoundedCornerShape(8.dp))
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(3) {
                LightProductCard(
                    modifier = Modifier.width(210.dp),
                    cornerRadius = 18.dp
                ) {
                    LightSkeletonBlock(
                        modifier = Modifier.fillMaxWidth().height(118.dp),
                        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                    )
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LightSkeletonBlock(modifier = Modifier.fillMaxWidth(0.75f).height(16.dp))
                        LightSkeletonBlock(modifier = Modifier.fillMaxWidth(0.55f).height(13.dp))
                        LightSkeletonBlock(modifier = Modifier.fillMaxWidth().height(34.dp), shape = CircleShape)
                    }
                }
            }
        }
    }
}

@Composable
fun LightFoodDirectorySkeletonList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("food_directory_skeleton"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(3) {
                LightSkeletonBlock(
                    modifier = Modifier.width(248.dp).height(142.dp),
                    shape = RoundedCornerShape(22.dp)
                )
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(4) {
                LightProductCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LightSkeletonBlock(
                            modifier = Modifier.size(80.dp),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LightSkeletonBlock(modifier = Modifier.fillMaxWidth(0.72f).height(18.dp))
                            LightSkeletonBlock(modifier = Modifier.fillMaxWidth(0.52f).height(14.dp))
                            LightSkeletonBlock(modifier = Modifier.fillMaxWidth(0.64f).height(13.dp))
                        }
                        LightSkeletonBlock(modifier = Modifier.size(34.dp), shape = CircleShape)
                    }
                }
            }
        }
    }
}

@Composable
fun LightHotelDetailSkeletonScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("hotel_detail_skeleton"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LightSkeletonBlock(
            modifier = Modifier.fillMaxWidth().height(190.dp),
            shape = RoundedCornerShape(22.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) {
                LightSkeletonBlock(modifier = Modifier.width(82.dp).height(34.dp), shape = CircleShape)
            }
        }
        repeat(4) {
            LightProductCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LightSkeletonBlock(modifier = Modifier.size(76.dp), shape = RoundedCornerShape(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LightSkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(18.dp))
                        LightSkeletonBlock(modifier = Modifier.fillMaxWidth(0.9f).height(14.dp))
                        LightSkeletonBlock(modifier = Modifier.width(72.dp).height(16.dp))
                    }
                    LightSkeletonBlock(modifier = Modifier.width(68.dp).height(36.dp), shape = CircleShape)
                }
            }
        }
    }
}
