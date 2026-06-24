package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.AiState
import com.example.viewmodel.MainViewModel
import java.io.File

@Composable
fun AppNavigationContainer(viewModel: MainViewModel) {
    var currentTab by remember { mutableStateOf("home") }
    var currentSubScreen by remember { mutableStateOf<String?>(null) } // "ai_coach", "upload_hud", "upload_sens"
    
    // Details overlays
    var detailPlayerId by remember { mutableStateOf<Int?>(null) }
    var detailHudId by remember { mutableStateOf<Int?>(null) }

    val context = LocalContext.current
    val inAppAlerts by viewModel.inAppNotifications.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (currentSubScreen == null) {
                BottomNavigationBar(
                    activeTab = currentTab,
                    onTabSelected = {
                        currentTab = it
                        viewModel.selectItem(null, null)
                    }
                )
            }
        },
        containerColor = CarbonDarkBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Background grid visual element
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridStep = 60.dp.toPx()
                val linePaint = Color(0xFF141922).copy(alpha = 0.4f)
                
                // Draw vertical grid lines
                var x = 0f
                while (x < size.width) {
                    drawLine(linePaint, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += gridStep
                }
                
                // Draw horizontal grid lines
                var y = 0f
                while (y < size.height) {
                    drawLine(linePaint, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += gridStep
                }
            }

            AnimatedContent(
                targetState = Triple(currentTab, currentSubScreen, inAppAlerts.firstOrNull()),
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(200))
                },
                label = "MainScreenTransition"
            ) { state ->
                val tab = state.first
                val sub = state.second

                when {
                    sub == "ai_coach" -> {
                        AiCoachScreen(
                            viewModel = viewModel,
                            onBack = { currentSubScreen = null }
                        )
                    }
                    sub == "upload_hud" -> {
                        UploadHudFormScreen(
                            viewModel = viewModel,
                            onBack = { currentSubScreen = null }
                        )
                    }
                    sub == "upload_sens" -> {
                        UploadSensFormScreen(
                            viewModel = viewModel,
                            onBack = { currentSubScreen = null }
                        )
                    }
                    else -> {
                        when (tab) {
                            "home" -> HomeScreen(
                                viewModel = viewModel,
                                onNavigateToAiCoach = { currentSubScreen = "ai_coach" },
                                onTabSelect = { currentTab = it }
                            )
                            "players" -> PlayersScreen(
                                viewModel = viewModel,
                                onViewDetail = { detailPlayerId = it }
                            )
                            "huds" -> HudsScreen(
                                viewModel = viewModel,
                                onOpenUploadForm = { currentSubScreen = "upload_hud" },
                                onViewDetail = { detailHudId = it }
                            )
                            "community" -> CommunityScreen(
                                viewModel = viewModel,
                                onOpenUploadSens = { currentSubScreen = "upload_sens" }
                            )
                            "profile" -> ProfileScreen(
                                viewModel = viewModel,
                                onViewPlayerDetail = { detailPlayerId = it },
                                onViewHudDetail = { detailHudId = it }
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal detailed dialogs for commenting/likes/spec review
    detailPlayerId?.let { playerId ->
        val players by viewModel.allPlayers.collectAsState()
        val player = players.find { it.id == playerId }
        if (player != null) {
            PlayerDetailDialog(
                player = player,
                viewModel = viewModel,
                onDismiss = { detailPlayerId = null }
            )
        }
    }

    detailHudId?.let { hudId ->
        val huds by viewModel.allHuds.collectAsState()
        val hud = huds.find { it.id == hudId }
        if (hud != null) {
            HudDetailDialog(
                hud = hud,
                viewModel = viewModel,
                onDismiss = { detailHudId = null }
            )
        }
    }
}

// --- Navigation Elements ---

@Composable
fun BottomNavigationBar(activeTab: String, onTabSelected: (String) -> Unit) {
    Surface(
        color = CarbonCardBg,
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, CarbonBorder),
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Default.Home,
                label = "Home",
                isActive = activeTab == "home",
                onClick = { onTabSelected("home") }
            )
            BottomNavItem(
                icon = Icons.Default.SportsEsports,
                label = "Players",
                isActive = activeTab == "players",
                onClick = { onTabSelected("players") }
            )
            BottomNavItem(
                icon = Icons.Default.GridOn,
                label = "HUDs",
                isActive = activeTab == "huds",
                onClick = { onTabSelected("huds") }
            )
            BottomNavItem(
                icon = Icons.Default.People,
                label = "Community",
                isActive = activeTab == "community",
                onClick = { onTabSelected("community") }
            )
            BottomNavItem(
                icon = Icons.Default.Person,
                label = "Profile",
                isActive = activeTab == "profile",
                onClick = { onTabSelected("profile") }
            )
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val activeColor = NeonCyan
    val inactiveColor = CarbonTextSecondary
    val scale by animateFloatAsState(if (isActive) 1.15f else 1.0f, label = "TabScale")

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.animateContentSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) activeColor else inactiveColor,
                modifier = Modifier
                    .size(if (isActive) 26.dp else 22.dp)
                    .drawBehind {
                        if (isActive) {
                            // Subtle ambient glow behind active icon
                            drawCircle(
                                color = activeColor.copy(alpha = 0.25f),
                                radius = size.minDimension * 0.8f,
                                center = center
                            )
                        }
                    }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = if (isActive) Color.White else inactiveColor,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

// --- Home Screen ---

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToAiCoach: () -> Unit,
    onTabSelect: (String) -> Unit
) {
    val players by viewModel.allPlayers.collectAsState()
    val huds by viewModel.allHuds.collectAsState()
    val notifications by viewModel.inAppNotifications.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            // App Main Esports Header (Elegant Dark Design)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NeonCyan, NeonBlue)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "FF",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black
                        )
                    }
                    Column {
                        Text(
                            text = "FF PRO SENSITIVITY",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontFamily = FontFamily.SansSerif
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "&& HUD ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CarbonTextSecondary,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "MASTER HUB",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = "Esports Logo",
                    tint = NeonCyan,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Independent Disclaimer Banner (MANDATORY - Elegant Dark styled)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1111)),
                border = BorderStroke(1.dp, Color(0xFF451A1A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Disclaimer",
                        tint = NeonOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "DISCLAIMER: This application is an independent fan community tool and has no official affiliation, sponsorship, or connection with Garena Free Fire or its developer partners.",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFFB3B3),
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // Hero Banner image loaded using Coil (from the generated file!)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(BorderStroke(1.dp, CarbonBorder), RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = File("/app/src/main/res/drawable/esports_neon_banner_1782292713004.jpg"),
                    contentDescription = "Neon Esports Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Dark neon overlay gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, CarbonDarkBg.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "GET PRO SENSITIVITIES",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Access configurations of global champions offline-first.",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Ticker-style notification center card
        if (notifications.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                    border = BorderStroke(1.dp, CarbonBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Alerts",
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LATEST HUD UPDATES",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = notifications.first(),
                            fontSize = 11.sp,
                            color = CarbonTextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // AI coach call-to-action banner (Elegant Dark design)
        item {
            val userDevice by viewModel.userDevice.collectAsState()
            val targetDevice = if (userDevice.isBlank() || userDevice == "Unknown") "Your Device" else userDevice
            
            Card(
                colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                border = BorderStroke(1.dp, CarbonBorder),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToAiCoach() }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(CarbonCardBg, CarbonDarkBg.copy(alpha = 0.6f))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AI OPTIMIZER",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = NeonCyan,
                                letterSpacing = 2.sp
                            )
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Coach",
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = "Get Pro Settings For\n$targetDevice",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = 24.sp
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = "Optimized for high FPS, zero recoil, and perfect drag headshots.",
                            fontSize = 11.sp,
                            color = CarbonTextSecondary
                        )
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Button(
                            onClick = { onNavigateToAiCoach() },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Text(
                                text = "CALIBRATE SENSITIVITY",
                                color = CarbonDarkBg,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }

        // Horizontal list of Trending Pro Players
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔥 TRENDING PROS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    TextButton(onClick = { onTabSelect("players") }) {
                        Text("SEE ALL", color = NeonCyan, fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(players.take(3)) { player ->
                        ProQuickCard(player = player, onClick = { onTabSelect("players") })
                    }
                }
            }
        }

        // Horizontal list of Trending HUD Layouts
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📐 POPULAR HUD LAYOUTS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    TextButton(onClick = { onTabSelect("huds") }) {
                        Text("SEE ALL", color = NeonCyan, fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(huds.take(3)) { hud ->
                        HudQuickCard(hud = hud, onClick = { onTabSelect("huds") })
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ProQuickCard(player: ProPlayer, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
        border = BorderStroke(1.dp, CarbonBorder),
        modifier = Modifier
            .width(170.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = player.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Official",
                    tint = NeonCyan,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = player.team,
                fontSize = 10.sp,
                color = CarbonTextSecondary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("GENERAL", fontSize = 8.sp, color = CarbonTextSecondary)
                    Text(
                        "${player.generalSens}%",
                        color = NeonGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text("RATING", fontSize = 8.sp, color = CarbonTextSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = NeonOrange,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            "${player.rating}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HudQuickCard(hud: HudConfig, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
        border = BorderStroke(1.dp, CarbonBorder),
        modifier = Modifier
            .width(170.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = hud.title,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = "By ${hud.author}",
                fontSize = 10.sp,
                color = CarbonTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = hud.category,
                        color = NeonCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Likes",
                        tint = NeonOrange,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        "${hud.likes}",
                        fontSize = 10.sp,
                        color = CarbonTextPrimary
                    )
                }
            }
        }
    }
}

// --- Players Screen ---

@Composable
fun PlayersScreen(
    viewModel: MainViewModel,
    onViewDetail: (Int) -> Unit
) {
    val players by viewModel.allPlayers.collectAsState()
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredPlayers = players.filter { player ->
        val matchesCategory = selectedCategory == "All" || player.category == selectedCategory
        val matchesSearch = player.name.contains(searchQuery, ignoreCase = true) ||
                player.device.contains(searchQuery, ignoreCase = true) ||
                player.team.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "🏆 PRO PLAYERS SENSITIVITIES",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = "Copy sensitivity coordinates from tournament-level professional players.",
            fontSize = 11.sp,
            color = CarbonTextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search player, device, or team...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = CarbonTextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CarbonCardBg,
                unfocusedContainerColor = CarbonCardBg,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = CarbonBorder
            ),
            shape = RoundedCornerShape(10.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Categories selection tab row
        val categories = listOf("All", "Sniper", "Rush", "Drag Headshot")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) NeonCyan else CarbonCardBg,
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            BorderStroke(1.dp, if (isSelected) NeonCyan else CarbonBorder),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.Black else CarbonTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredPlayers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No players found matching current parameters.", color = CarbonTextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPlayers) { player ->
                    PlayerCard(
                        player = player,
                        onFavoriteClick = { viewModel.togglePlayerFavorite(player) },
                        onViewDetail = { onViewDetail(player.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun PlayerCard(
    player: ProPlayer,
    onFavoriteClick: () -> Unit,
    onViewDetail: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
        border = BorderStroke(1.dp, CarbonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = player.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Verified Coach",
                        tint = NeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                }
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (player.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (player.isFavorite) NeonOrange else CarbonTextSecondary
                    )
                }
            }
            
            Text(
                text = "${player.team}  •  ${player.device}",
                fontSize = 11.sp,
                color = CarbonTextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick display bar of sensitivity specs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                SensSpecItem(name = "General", valStr = "${player.generalSens}")
                SensSpecItem(name = "Red Dot", valStr = "${player.redDot}")
                SensSpecItem(name = "2x Scope", valStr = "${player.scope2x}")
                SensSpecItem(name = "4x Scope", valStr = "${player.scope4x}")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(NeonOrange.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = player.category,
                            color = NeonOrange,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Default.Comment,
                        contentDescription = "Comments",
                        tint = CarbonTextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${player.commentsCount}",
                        fontSize = 11.sp,
                        color = CarbonTextSecondary
                    )
                }

                Button(
                    onClick = onViewDetail,
                    colors = ButtonDefaults.buttonColors(containerColor = CarbonBorder),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("VIEW FULL SETUPS", fontSize = 11.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SensSpecItem(name: String, valStr: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = name, fontSize = 8.sp, color = CarbonTextSecondary)
        Text(text = valStr, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NeonGreen)
    }
}

// --- HUD Gallery Screen ---

@Composable
fun HudsScreen(
    viewModel: MainViewModel,
    onOpenUploadForm: () -> Unit,
    onViewDetail: (Int) -> Unit
) {
    val huds by viewModel.allHuds.collectAsState()
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredHuds = huds.filter { hud ->
        val matchesCategory = selectedCategory == "All" || hud.category == selectedCategory
        val matchesSearch = hud.title.contains(searchQuery, ignoreCase = true) ||
                hud.author.contains(searchQuery, ignoreCase = true) ||
                hud.hudCode.contains(searchQuery)
        matchesCategory && matchesSearch
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "📐 PRO CUSTOM HUD GALLERY",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "Layout codes for 2-Finger, 3-Finger, and 4-Finger competitive HUD structures.",
                fontSize = 11.sp,
                color = CarbonTextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Search HUD
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search layout title, author, or code...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, "Search", tint = CarbonTextSecondary) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CarbonCardBg,
                    unfocusedContainerColor = CarbonCardBg,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = CarbonBorder
                ),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tab selects
            val categories = listOf("All", "2 Finger", "3 Finger", "4 Finger")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) NeonCyan else CarbonCardBg,
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                BorderStroke(1.dp, if (isSelected) NeonCyan else CarbonBorder),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.Black else CarbonTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredHuds.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No HUD layouts found.", color = CarbonTextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredHuds) { hud ->
                        HudItemCard(
                            hud = hud,
                            onFavoriteClick = { viewModel.toggleHudFavorite(hud) },
                            onViewDetail = { onViewDetail(hud.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }

        // Floating upload button
        FloatingActionButton(
            onClick = onOpenUploadForm,
            containerColor = NeonCyan,
            contentColor = Color.Black,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, "Upload HUD")
        }
    }
}

@Composable
fun HudItemCard(
    hud: HudConfig,
    onFavoriteClick: () -> Unit,
    onViewDetail: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
        border = BorderStroke(1.dp, CarbonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = hud.category,
                        color = NeonCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (hud.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (hud.isFavorite) NeonOrange else CarbonTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = hud.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Uploaded by ${hud.author}",
                fontSize = 11.sp,
                color = CarbonTextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = hud.description,
                fontSize = 11.sp,
                color = CarbonTextPrimary,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Code Copy Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, CarbonBorder), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("LAYOUT CODE", fontSize = 8.sp, color = CarbonTextSecondary)
                    Text(
                        text = hud.hudCode,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreen,
                        fontFamily = FontFamily.Monospace
                    )
                }
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(hud.hudCode))
                        Toast.makeText(context, "HUD code copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy HUD Code",
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Likes",
                        tint = NeonOrange,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${hud.likes}", fontSize = 11.sp, color = CarbonTextSecondary)
                    
                    Spacer(modifier = Modifier.width(16.dp))

                    Icon(
                        imageVector = Icons.Default.Comment,
                        contentDescription = "Comments",
                        tint = CarbonTextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${hud.commentsCount}", fontSize = 11.sp, color = CarbonTextSecondary)
                }

                Button(
                    onClick = onViewDetail,
                    colors = ButtonDefaults.buttonColors(containerColor = CarbonBorder),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text("COMMENT & RATE", fontSize = 10.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- Community Section ---

@Composable
fun CommunityScreen(
    viewModel: MainViewModel,
    onOpenUploadSens: () -> Unit
) {
    val posts by viewModel.communityPosts.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "👥 COMMUNITY PLATFORM",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "Share and discover custom configurations from active players.",
                    fontSize = 11.sp,
                    color = CarbonTextSecondary
                )
            }
            Button(
                onClick = onOpenUploadSens,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                modifier = Modifier.height(32.dp),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("SHARE", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (posts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No community posts available yet.", color = CarbonTextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(posts) { post ->
                    CommunityPostCard(
                        post = post,
                        onLike = { viewModel.likePost(post) },
                        onReport = {
                            viewModel.submitReport("COMMUNITY", post.id, "Inappropriate Content")
                            Toast.makeText(context, "Post reported to moderators.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun CommunityPostCard(
    post: CommunityPost,
    onLike: () -> Unit,
    onReport: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
        border = BorderStroke(1.dp, CarbonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "User Avatar",
                        tint = NeonCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(post.author, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        Text("Active Gladiator", fontSize = 9.sp, color = CarbonTextSecondary)
                    }
                }
                Box(
                    modifier = Modifier
                        .background(NeonOrange.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(post.category, color = NeonOrange, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = post.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = post.description,
                fontSize = 11.sp,
                color = CarbonTextPrimary
            )

            // Sensitivity configurations display inside community post (if applicable)
            if (post.sensGeneral != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    SensSpecItem(name = "General", valStr = "${post.sensGeneral}")
                    SensSpecItem(name = "Red Dot", valStr = "${post.sensRedDot}")
                    SensSpecItem(name = "2x Scope", valStr = "${post.sens2x}")
                    SensSpecItem(name = "4x Scope", valStr = "${post.sens4x}")
                }
            }

            // HUD configuration inline (if applicable)
            if (post.hudCode != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .border(BorderStroke(1.dp, CarbonBorder), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("HUD CODE", fontSize = 8.sp, color = CarbonTextSecondary)
                        Text(post.hudCode, fontWeight = FontWeight.Bold, color = NeonGreen, fontSize = 12.sp)
                    }
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(post.hudCode))
                            Toast.makeText(context, "HUD code copied!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, "Copy Code", tint = NeonCyan, modifier = Modifier.size(14.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onLike) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
                            contentDescription = "Like",
                            tint = if (post.isLiked) NeonCyan else CarbonTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        "${post.likes}",
                        fontSize = 11.sp,
                        color = CarbonTextSecondary
                    )
                }

                IconButton(onClick = onReport) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = "Report Content",
                        tint = CarbonTextSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// --- Upload Screens Forms ---

@Composable
fun UploadHudFormScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("3 Finger") }
    var description by remember { mutableStateOf("") }
    val author by viewModel.userName.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("UPLOAD CUSTOM HUD", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Layout Title") },
            placeholder = { Text("e.g. Master 3-Finger Global Claw") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("HUD Sharing Code") },
            placeholder = { Text("e.g. 7219-4829-1928-3847") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Select Finger Configuration Category", color = CarbonTextSecondary, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(4.dp))
        val cats = listOf("2 Finger", "3 Finger", "4 Finger")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cats.forEach { cat ->
                val isSelected = category == cat
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isSelected) NeonCyan else CarbonCardBg, RoundedCornerShape(8.dp))
                        .clickable { category = cat }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(cat, color = if (isSelected) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description & Sizing Tips") },
            placeholder = { Text("Describe fire button size, position, and why this layout is helpful.") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder),
            maxLines = 4
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (title.isBlank() || code.isBlank() || description.isBlank()) {
                    Toast.makeText(context, "Please complete all details.", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.uploadHud(title, category, code, author, description)
                    Toast.makeText(context, "HUD shared successfully!", Toast.LENGTH_SHORT).show()
                    onBack()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("PUBLISH LAYOUT", color = Color.Black, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun UploadSensFormScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Rush") }
    var general by remember { mutableStateOf(95) }
    var redDot by remember { mutableStateOf(90) }
    var scope2x by remember { mutableStateOf(85) }
    var scope4x by remember { mutableStateOf(80) }

    val author by viewModel.userName.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("SHARE SENSITIVITY PROFILE", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Profile Title") },
            placeholder = { Text("e.g. Laser S23 One-Tap settings") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Select Category", color = CarbonTextSecondary, fontSize = 11.sp)
        val categories = listOf("Rush", "Sniper", "Drag Headshot")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = category == cat
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isSelected) NeonCyan else CarbonCardBg, RoundedCornerShape(8.dp))
                        .clickable { category = cat }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(cat, color = if (isSelected) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("General: $general", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Slider(
            value = general.toFloat(),
            onValueChange = { general = it.toInt() },
            valueRange = 50f..100f,
            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
        )

        Text("Red Dot: $redDot", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Slider(
            value = redDot.toFloat(),
            onValueChange = { redDot = it.toInt() },
            valueRange = 50f..100f,
            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
        )

        Text("2x Scope: $scope2x", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Slider(
            value = scope2x.toFloat(),
            onValueChange = { scope2x = it.toInt() },
            valueRange = 50f..100f,
            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
        )

        Text("4x Scope: $scope4x", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Slider(
            value = scope4x.toFloat(),
            onValueChange = { scope4x = it.toInt() },
            valueRange = 50f..100f,
            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Additional Tips / DPI details") },
            placeholder = { Text("List any DPI changes, brand details or recommended layout tips.") },
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (title.isBlank() || description.isBlank()) {
                    Toast.makeText(context, "Please complete all fields.", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.uploadCommunitySens(title, author, category, description, general, redDot, scope2x, scope4x)
                    Toast.makeText(context, "Setup uploaded successfully!", Toast.LENGTH_SHORT).show()
                    onBack()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("UPLOAD SETUPS", color = Color.Black, fontWeight = FontWeight.Black)
        }
    }
}

// --- Detail Overlays (Comments & Ratings) ---

@Composable
fun PlayerDetailDialog(
    player: ProPlayer,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    viewModel.selectItem("PLAYER", player.id)
    val comments by viewModel.activeComments.collectAsState()
    var ratingVal by remember { mutableStateOf(5) }
    var commentText by remember { mutableStateOf("") }
    val author by viewModel.userName.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = CarbonDarkBg,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CarbonCardBg)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(player.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    IconButton(onClick = { viewModel.likePlayer(player) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ThumbUp, "Like", tint = NeonCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${player.likes}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("SPECIFICATIONS CALIBRATION", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Configured on: ${player.device}  •  ${player.team}", color = CarbonTextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    item {
                        SensitivityDetailMeter(label = "General Sensitivity", value = player.generalSens)
                        SensitivityDetailMeter(label = "Red Dot Sensitivity", value = player.redDot)
                        SensitivityDetailMeter(label = "2x Scope Sensitivity", value = player.scope2x)
                        SensitivityDetailMeter(label = "4x Scope Sensitivity", value = player.scope4x)
                        SensitivityDetailMeter(label = "Sniper Scope Sensitivity", value = player.sniperScope)
                        SensitivityDetailMeter(label = "Free Look Sensitivity", value = player.freeLook)
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = CarbonBorder)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("RATINGS & CRITICS FEEDBACK", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Leave comment / Rating
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                            border = BorderStroke(1.dp, CarbonBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Rate and Leave comments", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    (1..5).forEach { star ->
                                        Icon(
                                            imageVector = if (ratingVal >= star) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = "Star",
                                            tint = NeonOrange,
                                            modifier = Modifier
                                                .clickable { ratingVal = star }
                                                .size(28.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = commentText,
                                    onValueChange = { commentText = it },
                                    placeholder = { Text("Write your review...", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (commentText.isNotBlank()) {
                                            viewModel.addComment("PLAYER", player.id, author, commentText)
                                            commentText = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("SUBMIT REVIEW", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    items(comments) { comment ->
                        CommentItemRow(comment = comment, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun HudDetailDialog(
    hud: HudConfig,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    viewModel.selectItem("HUD", hud.id)
    val comments by viewModel.activeComments.collectAsState()
    var commentText by remember { mutableStateOf("") }
    val author by viewModel.userName.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = CarbonDarkBg,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CarbonCardBg)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(hud.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    IconButton(onClick = { viewModel.likeHud(hud) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ThumbUp, "Like", tint = NeonCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${hud.likes}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(hud.category, color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Author: ${hud.author}", color = CarbonTextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(hud.description, color = CarbonTextPrimary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Copy Code box
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
                            border = BorderStroke(1.5.dp, NeonGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("HUD SHARING CODE", fontSize = 9.sp, color = CarbonTextSecondary)
                                    Text(hud.hudCode, fontSize = 18.sp, fontWeight = FontWeight.Black, color = NeonGreen, fontFamily = FontFamily.Monospace)
                                }
                                Icon(Icons.Default.ContentCopy, "Copy", tint = NeonCyan, modifier = Modifier.size(24.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Divider(color = CarbonBorder)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("USER DISCUSSIONS", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            placeholder = { Text("Discuss or report layout issues...", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (commentText.isNotBlank()) {
                                    viewModel.addComment("HUD", hud.id, author, commentText)
                                    commentText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.align(Alignment.End),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("POST COMMENT", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    items(comments) { comment ->
                        CommentItemRow(comment = comment, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun SensitivityDetailMeter(label: String, value: Int) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = CarbonTextPrimary, fontSize = 11.sp)
            Text("$value%", color = NeonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { value.toFloat() / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = NeonCyan,
            trackColor = CarbonBorder
        )
    }
}

@Composable
fun CommentItemRow(comment: Comment, viewModel: MainViewModel) {
    val author by viewModel.userName.collectAsState()
    val isAuthorAdmin by viewModel.isAdminAuthenticated.collectAsState()

    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
        border = BorderStroke(1.dp, CarbonBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(comment.author, fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 11.sp)
                    if (comment.author == author) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .background(NeonOrange.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                                .padding(horizontal = 4.dp)
                        ) {
                            Text("YOU", fontSize = 8.sp, color = NeonOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(comment.content, color = CarbonTextPrimary, fontSize = 11.sp)
            }
            if (comment.author == author || isAuthorAdmin) {
                IconButton(onClick = { viewModel.deleteComment(comment.id) }) {
                    Icon(Icons.Default.Delete, "Delete Comment", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// --- AI Coach Screen ---

@Composable
fun AiCoachScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val aiState by viewModel.aiState.collectAsState()
    
    // Auto populate from user profile
    val profileDevice by viewModel.userDevice.collectAsState()
    val profileRam by viewModel.userRam.collectAsState()
    val profilePlayStyle by viewModel.userPlayStyle.collectAsState()

    var deviceModel by remember { mutableStateOf(profileDevice) }
    var ramGb by remember { mutableStateOf(profileRam) }
    var playStyle by remember { mutableStateOf(profilePlayStyle) }
    var focusCategory by remember { mutableStateOf("Rush") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = {
                    viewModel.resetAiState()
                    onBack()
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeonCyan)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("AI SENSITIVITY CALIBRATION", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = aiState) {
            is AiState.Idle -> {
                Text(
                    text = "Calibrate Free Fire headshot coordinates specifically matching your device hardware specs. Gemini will analyze hardware latency and calculate ideal friction curves.",
                    fontSize = 11.sp,
                    color = CarbonTextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = deviceModel,
                    onValueChange = { deviceModel = it },
                    label = { Text("Device Brand & Model") },
                    placeholder = { Text("e.g. Galaxy S23 Ultra, iPhone 15") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = ramGb,
                    onValueChange = { ramGb = it },
                    label = { Text("System RAM (GB)") },
                    placeholder = { Text("e.g. 8, 12, 16") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Your Combat Focus / Shot Category", color = CarbonTextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                val modes = listOf("Rush", "Sniper", "Drag Headshot")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    modes.forEach { m ->
                        val isSelected = focusCategory == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isSelected) NeonCyan else CarbonCardBg, RoundedCornerShape(8.dp))
                                .border(BorderStroke(1.dp, if (isSelected) NeonCyan else CarbonBorder), RoundedCornerShape(8.dp))
                                .clickable { focusCategory = m }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(m, color = if (isSelected) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (deviceModel.isBlank() || ramGb.isBlank()) {
                            Toast.makeText(context, "Please supply device hardware specs.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.getAiRecommendation(deviceModel, ramGb, playStyle, focusCategory)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SYNTHESIZE AI COORDINATES", color = Color.Black, fontWeight = FontWeight.Black)
                }
            }
            is AiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .height(350.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NeonCyan)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Connecting Gemini API...", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Analyzing device friction curves...", fontSize = 10.sp, color = CarbonTextSecondary)
                    }
                }
            }
            is AiState.Success -> {
                val recommendation = state.data
                Text(
                    text = "Calibrated parameters compiled successfully matching $deviceModel.",
                    fontSize = 11.sp,
                    color = CarbonTextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Calibration Dashboard
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                    border = BorderStroke(1.5.dp, NeonGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🧬 SYSTEM CALIBRATION SETTINGS", fontWeight = FontWeight.Bold, color = NeonGreen, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        SensitivityDetailMeter(label = "General Sensitivity", value = recommendation.general)
                        SensitivityDetailMeter(label = "Red Dot Sensitivity", value = recommendation.redDot)
                        SensitivityDetailMeter(label = "2x Scope Sensitivity", value = recommendation.scope2x)
                        SensitivityDetailMeter(label = "4x Scope Sensitivity", value = recommendation.scope4x)
                        SensitivityDetailMeter(label = "Sniper Scope", value = recommendation.sniperScope)
                        SensitivityDetailMeter(label = "Free Look", value = recommendation.freeLook)

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = CarbonBorder)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("RECOMMENDED DPI", fontSize = 8.sp, color = CarbonTextSecondary)
                                Text("${recommendation.dpi}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NeonOrange)
                            }
                            Box(
                                modifier = Modifier
                                    .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("HIGH FLOW SPEED", color = NeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("AI COACH EXPLANATION & TIPS", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = recommendation.reasoning,
                    fontSize = 12.sp,
                    color = CarbonTextPrimary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.resetAiState()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CarbonBorder),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("RE-CALIBRATE", color = Color.White)
                    }

                    Button(
                        onClick = {
                            viewModel.updateProfile(
                                viewModel.userName.value,
                                deviceModel,
                                ramGb,
                                focusCategory
                            )
                            Toast.makeText(context, "AI recommendations applied to Profile!", Toast.LENGTH_SHORT).show()
                            viewModel.resetAiState()
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("SAVE TO PROFILE", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
            is AiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Error, "Error", tint = Color.Red, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Failed to query API: ${state.message}", color = CarbonTextPrimary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.resetAiState() },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                        ) {
                            Text("Retry", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

// --- Profile Screen & Admin Moderation Panel ---

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onViewPlayerDetail: (Int) -> Unit,
    onViewHudDetail: (Int) -> Unit
) {
    val author by viewModel.userName.collectAsState()
    val device by viewModel.userDevice.collectAsState()
    val ram by viewModel.userRam.collectAsState()
    val playStyle by viewModel.userPlayStyle.collectAsState()
    val notifyTrending by viewModel.notifyTrending.collectAsState()
    val notifyDaily by viewModel.notifyDaily.collectAsState()

    val favPlayers by viewModel.favoritePlayers.collectAsState()
    val favHuds by viewModel.favoriteHuds.collectAsState()

    val context = LocalContext.current

    // Edit profile state
    var isEditing by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(author) }
    var editDevice by remember { mutableStateOf(device) }
    var editRam by remember { mutableStateOf(ram) }

    // Admin authorization states
    var showAdminLogin by remember { mutableStateOf(false) }
    var adminPassword by remember { mutableStateOf("") }
    val isAdmin by viewModel.isAdminAuthenticated.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("👤 COMBATANT PROFILE & SETTINGS", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Profile Editor Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                border = BorderStroke(1.dp, CarbonBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (isEditing) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Gamertag") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editDevice,
                            onValueChange = { editDevice = it },
                            label = { Text("Device") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editRam,
                            onValueChange = { editRam = it },
                            label = { Text("RAM (GB)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                viewModel.updateProfile(editName, editDevice, editRam, playStyle)
                                isEditing = false
                                Toast.makeText(context, "Profile settings saved!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("SAVE DETAILS", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBox, "Profile", tint = NeonCyan, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(author, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                                Text("Class: Global Sensitivity Coach", fontSize = 11.sp, color = NeonOrange, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = CarbonBorder)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("DEVICE BRAND", fontSize = 8.sp, color = CarbonTextSecondary)
                                Text(device, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                            Column {
                                Text("RAM CALIB", fontSize = 8.sp, color = CarbonTextSecondary)
                                Text("$ram GB", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                            Column {
                                Text("PLAYSTYLE", fontSize = 8.sp, color = CarbonTextSecondary)
                                Text(playStyle, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NeonGreen)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                editName = author
                                editDevice = device
                                editRam = ram
                                isEditing = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CarbonBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("EDIT PROFILE DETAILS", color = NeonCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Favorites Lists
        item {
            Text("⭐ SAVED SETTINGS & HUDS", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
        }

        if (favPlayers.isEmpty() && favHuds.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                    border = BorderStroke(1.dp, CarbonBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No saved items yet. Tap heart icon on players/HUDs to save.", fontSize = 11.sp, color = CarbonTextSecondary, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(favPlayers) { player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CarbonCardBg, RoundedCornerShape(8.dp))
                        .border(BorderStroke(1.dp, CarbonBorder), RoundedCornerShape(8.dp))
                        .clickable { onViewPlayerDetail(player.id) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(player.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("Sensitivity: ${player.category}", fontSize = 10.sp, color = CarbonTextSecondary)
                    }
                    Icon(Icons.Default.ArrowForwardIos, "Open", tint = NeonCyan, modifier = Modifier.size(12.dp))
                }
            }

            items(favHuds) { hud ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CarbonCardBg, RoundedCornerShape(8.dp))
                        .border(BorderStroke(1.dp, CarbonBorder), RoundedCornerShape(8.dp))
                        .clickable { onViewHudDetail(hud.id) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(hud.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("HUD sharing code: ${hud.hudCode}", fontSize = 10.sp, color = CarbonTextSecondary)
                    }
                    Icon(Icons.Default.ArrowForwardIos, "Open", tint = NeonCyan, modifier = Modifier.size(12.dp))
                }
            }
        }

        // Notification toggles
        item {
            Text("🎛️ LOCAL PUSH ALERTS CONFIG", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                border = BorderStroke(1.dp, CarbonBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Trending HUD Layout Alerts", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            Text("Notify immediately when a pro updates layouts.", fontSize = 10.sp, color = CarbonTextSecondary)
                        }
                        Switch(
                            checked = notifyTrending,
                            onCheckedChange = { viewModel.toggleTrendingNotification() },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonCyan.copy(alpha = 0.5f))
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Daily Headshot Sens Updates", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            Text("Notify daily with trending sensitivities.", fontSize = 10.sp, color = CarbonTextSecondary)
                        }
                        Switch(
                            checked = notifyDaily,
                            onCheckedChange = { viewModel.toggleDailyNotification() },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonCyan.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }

        // Expanding T&C and Privacy policy section
        item {
            var expandLegal by remember { mutableStateOf(false) }
            Card(
                colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                border = BorderStroke(1.dp, CarbonBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandLegal = !expandLegal },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, "Legal", tint = NeonCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Privacy Policy & Terms of Service", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        }
                        Icon(
                            imageVector = if (expandLegal) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expand",
                            tint = NeonCyan
                        )
                    }
                    if (expandLegal) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "PRIVACY POLICY:\nWe protect your local calibration details. No private profiling data is extracted. Sensitivity analysis is simulated locally on SQLite and processed securely on Gemini API.\n\nTERMS OF CONDITIONS:\nUser uploaded content must not contain abusive terms. Moderation tools and reporting mechanisms are continuously enforced by admins. All configurations provided are theoretical recommendations.",
                            fontSize = 11.sp,
                            color = CarbonTextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Admin panel login section
        item {
            if (!isAdmin) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F151F)),
                    border = BorderStroke(1.dp, CarbonBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAdminLogin = !showAdminLogin },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, "Admin", tint = NeonCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ADMIN PANEL ACCESS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                            Icon(
                                imageVector = if (showAdminLogin) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Expand",
                                tint = NeonCyan
                            )
                        }
                        if (showAdminLogin) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = adminPassword,
                                onValueChange = { adminPassword = it },
                                label = { Text("Enter Moderator Code") },
                                placeholder = { Text("Code: admin123") },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CarbonBorder)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (viewModel.authenticateAdmin(adminPassword)) {
                                        Toast.makeText(context, "Admin access granted!", Toast.LENGTH_SHORT).show()
                                        adminPassword = ""
                                    } else {
                                        Toast.makeText(context, "Invalid admin credentials.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("AUTHENTICATE ADMIN", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Fully visible integrated Admin panel
                AdminDashboardView(viewModel = viewModel)
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun AdminDashboardView(viewModel: MainViewModel) {
    val reports by viewModel.reports.collectAsState()
    val players by viewModel.allPlayers.collectAsState()
    val huds by viewModel.allHuds.collectAsState()
    val context = LocalContext.current

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF150A0A)),
        border = BorderStroke(1.5.dp, Color.Red.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔴 MODERATION ADMIN DASHBOARD", fontWeight = FontWeight.Black, color = Color.Red, fontSize = 13.sp)
                TextButton(onClick = { viewModel.logoutAdmin() }) {
                    Text("LOGOUT", color = CarbonTextSecondary, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Stats Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AdminStatBox(label = "Pros Database", count = players.size)
                AdminStatBox(label = "HUD Configurations", count = huds.size)
                AdminStatBox(label = "Pending Reports", count = reports.size)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = Color.Red.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(10.dp))

            Text("ACTIVE CONTENT REPORTS", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))

            if (reports.isEmpty()) {
                Text("No pending content flags. Community is clean!", color = CarbonTextSecondary, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            } else {
                reports.forEach { report ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CarbonCardBg),
                        border = BorderStroke(1.dp, CarbonBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Type: ${report.targetType} (ID: ${report.targetId})", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 11.sp)
                                Text("PENDING MOD", color = NeonOrange, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Reason: ${report.reason}", fontSize = 11.sp, color = CarbonTextPrimary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.resolveReport(report, "DISMISS_REPORT")
                                        Toast.makeText(context, "Report cleared as safe.", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CarbonBorder),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .height(26.dp)
                                        .padding(end = 8.dp)
                                ) {
                                    Text("KEEP CONTENT", fontSize = 10.sp, color = Color.White)
                                }

                                Button(
                                    onClick = {
                                        viewModel.resolveReport(report, "DELETE_CONTENT")
                                        Toast.makeText(context, "Content purged and deleted.", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text("PURGE CONTENT", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.AdminStatBox(label: String, count: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonDarkBg),
        border = BorderStroke(1.dp, CarbonBorder),
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 8.sp, color = CarbonTextSecondary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            Text("$count", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.White)
        }
    }
}
