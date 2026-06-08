package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AchievementEntity
import com.example.data.DailyLogEntity
import com.example.ui.theme.*

@Composable
fun AICoachScreen(
    currentLog: DailyLogEntity,
    allLogs: List<DailyLogEntity>,
    achievements: List<AchievementEntity>,
    viewModel: Project22ViewModel,
    modifier: Modifier = Modifier
) {
    val aiBriefing by viewModel.aiCoachState.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    var activeSubView by remember { mutableStateOf("COACH") } // "COACH" or "BADGES"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
    ) {
        // Toggle HUD sub-menu switches
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CarbonBlack, shape = RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = { activeSubView = "COACH" },
                    modifier = Modifier.weight(1f).testTag("coach_view_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubView == "COACH") CardGray else Color.Transparent,
                        contentColor = if (activeSubView == "COACH") NeonCyan else LightGray
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("COACH BRIEF", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { activeSubView = "BADGES" },
                    modifier = Modifier.weight(1f).testTag("badges_view_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubView == "BADGES") CardGray else Color.Transparent,
                        contentColor = if (activeSubView == "BADGES") NeonCyan else LightGray
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.MilitaryTech, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("BADGES & STATS", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (activeSubView == "COACH") {
            // MODULE 12: AI COMMAND COACH briefing terminal
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonBlack),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(if (isAiLoading) NeonCyan else EmeraldGreen, CircleShape)
                                        .align(Alignment.CenterVertically)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "TACTICAL AI COMMAND TERMINAL",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            
                            IconButton(
                                onClick = { viewModel.requestAICoachFeedback(force = true) },
                                modifier = Modifier.size(24.dp).testTag("refresh_ai_btn")
                            ) {
                                val rotation = remember { Animatable(0f) }
                                LaunchedEffect(isAiLoading) {
                                    if (isAiLoading) {
                                        rotation.animateTo(
                                            targetValue = 360f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(1200, easing = LinearEasing),
                                                repeatMode = RepeatMode.Restart
                                            )
                                        )
                                    } else {
                                        rotation.snapTo(0f)
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    tint = NeonCyan,
                                    modifier = Modifier.rotate(rotation.value)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Output readout styled like custom tactical screen
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DeepBlack, RoundedCornerShape(8.dp))
                                .border(0.5.dp, LightGray.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            if (isAiLoading) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(32.dp))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "PINGING MILITARY SATELLITE COGNITIVE NETWORKS...",
                                        color = LightGray,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                Text(
                                    text = aiBriefing.ifEmpty { 
                                        "■ BOOT COGNITIVE INTERFACE: Press the Refresh tool to query the live tactical coach briefing."
                                    },
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Security caution block
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DEEP SECURITY PROXY ENABLED",
                                color = DarkGray,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp
                            )
                        }
                    }
                }
            }

            // Simple micro analytics trends
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardGray),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "WEIGHT METRIC HISTORY SHRED (KG)",
                            color = ElectricBlue,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        if (allLogs.isNotEmpty()) {
                            val weights = allLogs.sortedBy { it.date }.map { it.weight }
                            CustomTrendLineChart(points = weights, modifier = Modifier.fillMaxWidth().height(100.dp))
                        }
                    }
                }
            }
            
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardGray),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "DAILY HABIT INTEGRATED CONSISTENCY score %",
                            color = ElectricBlue,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        if (allLogs.isNotEmpty()) {
                            val scores = allLogs.sortedBy { it.date }.map { it.calculateScore().toDouble() }
                            CustomTrendLineChart(points = scores, modifier = Modifier.fillMaxWidth().height(100.dp))
                        }
                    }
                }
            }
        } else {
            // Achievements badges grid
            item {
                Column {
                    Text(
                        text = "TACTICAL ACHIEVEMENT SYSTEM",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Complete physical habit targets to unlock dynamic operational badges",
                        color = LightGray,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 11.sp
                    )
                }
            }
            
            // Badge loop list inside LazyColumn items
            items(achievements.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { badge ->
                        BadgeCell(badge = badge, modifier = Modifier.weight(1f))
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeCell(
    badge: AchievementEntity,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (badge.isUnlocked) CarbonBlack else CardGray
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (badge.isUnlocked) NeonCyan.copy(alpha = 0.4f) else Color.Transparent
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        if (badge.isUnlocked) ElectricBlue.copy(alpha = 0.15f) else Color(0xFF222226),
                        CircleShape
                    )
                    .border(
                        1.dp,
                        if (badge.isUnlocked) NeonCyan else DarkGray.copy(alpha = 0.3f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getBadgeIcon(badge.iconName),
                    contentDescription = null,
                    tint = if (badge.isUnlocked) NeonCyan else DarkGray,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = badge.title,
                color = if (badge.isUnlocked) Color.White else LightGray,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(2.dp))
            
            Text(
                text = badge.description,
                color = DarkGray,
                fontSize = 8.sp,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                maxLines = 2
            )
            
            if (badge.isUnlocked && !badge.unlockedDate.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(EmeraldGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "SECURED ${badge.unlockedDate}",
                        color = EmeraldGreen,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "LOCKED STATUS",
                    color = DarkGray,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun getBadgeIcon(name: String): ImageVector {
    return when (name) {
        "fitness_center" -> Icons.Default.FitnessCenter
        "shield" -> Icons.Default.Shield
        "fortress" -> Icons.Default.Castle
        "military_tech" -> Icons.Default.MilitaryTech
        "bolt" -> Icons.Default.ElectricBolt
        "directions_run" -> Icons.Default.DirectionsRun
        "speed" -> Icons.Default.Speed
        "emoji_events" -> Icons.Default.EmojiEvents
        else -> Icons.Default.Star
    }
}
