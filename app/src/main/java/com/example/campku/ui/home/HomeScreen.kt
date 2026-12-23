package com.example.campku.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.campku.appViewModel
import com.example.campku.data.local.PhotoStorage
import com.example.campku.data.model.Dashboard
import com.example.campku.data.model.User
import com.example.campku.ui.components.LoadingButton
import com.example.campku.ui.components.OnResume
import com.example.campku.ui.components.PhotoImage
import com.example.campku.ui.components.SectionTitle
import com.example.campku.ui.components.StateContent
import com.example.campku.ui.components.pressScale
import com.example.campku.ui.navigation.MainScreen
import com.example.campku.ui.navigation.Routes
import com.example.campku.ui.theme.Campfire40
import com.example.campku.ui.theme.CampfireBright
import com.example.campku.ui.theme.CampfireDeep
import com.example.campku.ui.theme.ForestBright
import com.example.campku.ui.theme.ForestDeep
import com.example.campku.ui.theme.StatusLate
import com.example.campku.ui.theme.StatusOrdered
import com.example.campku.ui.theme.StatusRented
import com.example.campku.ui.theme.StatusReturned
import com.example.campku.util.formatRupiah

@Composable
fun HomeScreen(navController: NavHostController, user: User) {
    val isAdmin = user.isAdmin
    val vm = appViewModel(key = "home_${user.id}") {
        HomeViewModel(it.dashboardRepository, it.equipmentRepository, it.rentalRepository, isAdmin)
    }
    val state by vm.state.collectAsStateWithLifecycle()

    OnResume { vm.load() }

    MainScreen(navController = navController, isAdmin = isAdmin, title = "CampKu") { padding ->
        StateContent(state, onRetry = { vm.load(silent = false) }, modifier = Modifier.padding(padding)) { data ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Greeting(user)
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle(if (isAdmin) "Ringkasan Dashboard" else "Ringkasan Sewa Saya")
                    SummaryGrid(data.summary, isAdmin)
                    Spacer(Modifier.height(4.dp))
                    LoadingButton(
                        text = "Buat Penyewaan Baru",
                        onClick = { navController.navigate(Routes.rentalForm()) { launchSingleTop = true } },
                        loading = false,
                        accent = true,
                        leadingIcon = Icons.Filled.AddShoppingCart,
                    )
                    if (isAdmin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AdminQuickTile(
                                label = "Paket",
                                icon = Icons.Filled.AutoAwesome,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Routes.PACKAGE_PLANNER) { launchSingleTop = true } },
                            )
                            AdminQuickTile(
                                label = "Laporan",
                                icon = Icons.Filled.BarChart,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Routes.REPORTS) { launchSingleTop = true } },
                            )
                            AdminQuickTile(
                                label = "Kategori",
                                icon = Icons.Filled.Category,
                                color = StatusRented,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Routes.CATEGORIES) { launchSingleTop = true } },
                            )
                            AdminQuickTile(
                                label = "Pengguna",
                                icon = Icons.Filled.ManageAccounts,
                                color = StatusOrdered,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Routes.USERS) { launchSingleTop = true } },
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { navController.navigate(Routes.PACKAGE_PLANNER) { launchSingleTop = true } },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Paket Otomatis")
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    SectionTitle("Alat Populer")
                }
                if (data.popular.isEmpty()) {
                    Text(
                        "Belum ada alat.",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(data.popular, key = { it.id }) { e ->
                            val cardInteraction = remember { MutableInteractionSource() }
                            val cardShape = RoundedCornerShape(22.dp)
                            Surface(
                                onClick = { navController.navigate(Routes.equipmentDetail(e.id)) },
                                interactionSource = cardInteraction,
                                modifier = Modifier
                                    .width(178.dp)
                                    .height(198.dp)
                                    .pressScale(cardInteraction, pressedScale = 0.96f)
                                    .shadow(
                                        elevation = 8.dp,
                                        shape = cardShape,
                                        ambientColor = ForestDeep.copy(alpha = 0.22f),
                                        spotColor = ForestDeep.copy(alpha = 0.30f),
                                    ),
                                shape = cardShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            ) {
                                Box(Modifier.fillMaxSize()) {
                                    PhotoImage(
                                        kind = PhotoStorage.KIND_EQUIPMENT,
                                        id = e.id,
                                        serverPath = e.photoPath,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                    )
                                    // Scrim bawah lembut agar teks & harga selalu tajam dan sinematik
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(118.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Transparent,
                                                        Color(0xB808140C),
                                                        Color(0xEB07120A),
                                                    ),
                                                ),
                                            ),
                                    )
                                    Surface(
                                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                                        shape = RoundedCornerShape(50),
                                        color = (if (e.stock > 0) StatusReturned else StatusLate).copy(alpha = 0.92f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                    ) {
                                        Text(
                                            if (e.stock > 0) "Stok ${e.stock}" else "Habis",
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            e.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Campfire40,
                                            ) {
                                                Text(
                                                    "${formatRupiah(e.dailyPrice)}/hr",
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                )
                                            }
                                            if (e.rentCount > 0) {
                                                Text(
                                                    "${e.rentCount}×",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White.copy(alpha = 0.85f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PromoBanner(isAdmin: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Promo Spesial: Sewa 2 Hari Jadi 3 Hari!",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    if (isAdmin) {
                        "Admin dapat memberikan bonus +1 hari gratis untuk penyewaan minimal 2 hari melalui menu Detail Sewa atau Form Sewa."
                    } else {
                        "Sewa alat minimal 2 hari dapat bonus +1 hari gratis (total jadi 3 hari tanpa biaya tambahan)! Bonus diberikan oleh Administrator saat pesanan diverifikasi."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                )
            }
        }
    }
}

@Composable
private fun AdminQuickTile(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 0.93f)
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = color.copy(alpha = 0.24f),
                spotColor = color.copy(alpha = 0.30f),
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, color.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(color.copy(alpha = 0.14f), MaterialTheme.colorScheme.surface),
                    ),
                )
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(4.dp, RoundedCornerShape(13.dp), ambientColor = color, spotColor = color)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(color, color.copy(alpha = 0.78f)),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(21.dp))
            }
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Greeting(user: User) {
    val heroShape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 12.dp)
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = heroShape,
                ambientColor = ForestDeep.copy(alpha = 0.42f),
                spotColor = ForestDeep.copy(alpha = 0.55f),
            )
            .clip(heroShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(ForestDeep, Color(0xFF195932), ForestBright),
                ),
            ),
    ) {
        // Atmosfer alam CampKu: cahaya matahari hangat + 3 lapisan puncak gunung
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FFB74D), Color(0x18FF8F00), Color.Transparent),
                    center = Offset(w * 0.86f, h * 0.22f),
                    radius = h * 0.95f,
                ),
                radius = h * 0.95f,
                center = Offset(w * 0.86f, h * 0.22f),
            )
            val farRidge = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.70f)
                lineTo(w * 0.22f, h * 0.36f)
                lineTo(w * 0.48f, h * 0.64f)
                lineTo(w * 0.76f, h * 0.20f)
                lineTo(w, h * 0.48f)
                lineTo(w, h)
                close()
            }
            drawPath(farRidge, color = Color.White.copy(alpha = 0.08f))

            val midRidge = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.30f, h)
                lineTo(w * 0.62f, h * 0.46f)
                lineTo(w * 0.82f, h * 0.68f)
                lineTo(w, h * 0.50f)
                lineTo(w, h)
                close()
            }
            drawPath(midRidge, color = Color.White.copy(alpha = 0.12f))

            val nearRidge = Path().apply {
                moveTo(w * 0.55f, h)
                lineTo(w * 0.78f, h * 0.68f)
                lineTo(w, h * 0.82f)
                lineTo(w, h)
                close()
            }
            drawPath(nearRidge, color = ForestDeep.copy(alpha = 0.35f))
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f)),
            ) {
                Text(
                    if (user.isAdmin) "Admin Basecamp" else "Penyewa CampKu",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Text(
                "Halo, ${user.name}!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Text(
                if (user.isAdmin) "Kelola alat dan penyewaan camping hari ini."
                else "Siap berpetualang? Pilih alat camping favoritmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.90f),
            )
        }
    }
}

@Composable
private fun SummaryGrid(summary: Dashboard, isAdmin: Boolean) {
    val items = if (isAdmin) {
        listOf(
            StatItem("Alat Tersedia", "${summary.availableEquipment}", "dari ${summary.totalEquipment} jenis", Icons.Filled.Inventory2, StatusReturned),
            StatItem("Sewa Aktif", "${summary.activeRentals}", "sedang disewa", Icons.Filled.ShoppingBag, StatusRented),
            StatItem("Terlambat", "${summary.lateRentals}", "lewat jatuh tempo", Icons.Filled.Warning, StatusLate),
            StatItem("Dipesan", "${summary.pendingRentals}", "menunggu diambil", Icons.Filled.Schedule, StatusOrdered),
        )
    } else {
        listOf(
            StatItem("Dipesan", "${summary.pendingRentals}", "menunggu diambil", Icons.Filled.Schedule, StatusOrdered),
            StatItem("Sedang Disewa", "${summary.activeRentals}", "aktif", Icons.Filled.ShoppingBag, StatusRented),
            StatItem("Terlambat", "${summary.lateRentals}", "segera kembalikan", Icons.Filled.Warning, StatusLate),
            StatItem("Selesai", "${summary.returnedRentals}", "dikembalikan", Icons.Filled.CheckCircle, StatusReturned),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { StatCard(it, Modifier.weight(1f)) }
            }
        }
    }
}

private data class StatItem(
    val title: String,
    val value: String,
    val caption: String,
    val icon: ImageVector,
    val color: Color,
)

@Composable
private fun StatCard(item: StatItem, modifier: Modifier = Modifier) {
    val cardShape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier.shadow(
            elevation = 7.dp,
            shape = cardShape,
            ambientColor = item.color.copy(alpha = 0.22f),
            spotColor = item.color.copy(alpha = 0.28f),
        ),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, item.color.copy(alpha = 0.30f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            item.color.copy(alpha = 0.18f),
                            item.color.copy(alpha = 0.05f),
                            MaterialTheme.colorScheme.surface,
                        ),
                    ),
                ),
        ) {
            // Ikon watermark halus di pojok kanan bawah untuk kedalaman visual
            Icon(
                item.icon,
                contentDescription = null,
                tint = item.color.copy(alpha = 0.10f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 4.dp)
                    .size(56.dp)
                    .rotate(-12f),
            )
            Column(
                Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .shadow(3.dp, RoundedCornerShape(11.dp), ambientColor = item.color, spotColor = item.color)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Brush.linearGradient(listOf(item.color, item.color.copy(alpha = 0.78f)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(item.icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        item.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    item.value,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = item.color,
                )
                Text(
                    item.caption,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

