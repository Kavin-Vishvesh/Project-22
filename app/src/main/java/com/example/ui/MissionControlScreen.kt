package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyLogEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MissionControlScreen(
    currentLog: DailyLogEntity,
    viewModel: Project22ViewModel,
    modifier: Modifier = Modifier
) {
    val dayIndex = viewModel.getMissionDayIndex(currentLog.date)
    val daysRemaining = viewModel.getMissionDaysRemaining(currentLog.date)
    val totalTransformationDays = 131
    
    // Calculate transformation percentage based on current weight loss progress
    // Weight goes from 74.2 down to 67.0
    val weightLost = (74.2 - currentLog.weight).coerceAtLeast(0.0)
    val transformationPct = ((weightLost / 7.2) * 100).coerceIn(0.0, 100.0)

    val todayScore = currentLog.calculateScore()
    
    // Predictive models
    val actualLossRate = if (dayIndex > 1) weightLost / dayIndex else 0.05
    val projectedOctOutcome = (currentLog.weight - (daysRemaining * actualLossRate)).coerceAtLeast(60.0)
    val successProbability = ((todayScore + (100 - currentLog.weight.coerceIn(67.0, 100.0) * 1.2)) / 1.3).coerceIn(20.0, 99.0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
    ) {
        // Dolby Cinema Lighting Glow Effect Top
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .blur(20.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ElectricBlue.copy(alpha = 0.4f), Color.Transparent),
                                center = Offset(size.width / 2, -10f),
                                radius = size.width / 1.5f
                            )
                        )
                    }
            )
        }

        // Header branding hud
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "HYBRIDX // CONSOLE",
                    color = ElectricBlue,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "DAY $dayIndex / $totalTransformationDays",
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Mission Status Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MISSION STATUS",
                        color = LightGray,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${String.format("%.1f", transformationPct)}%",
                        color = NeonCyan,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(6.dp))
                
                // Mission Status Custom Drawn Progress Block
                CustomMissionCompletionBar(progress = transformationPct.toFloat() / 100f)
            }
        }

        // Countdown HUD banner (October 22, 2026)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CarbonBlack),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Timer",
                        tint = NeonCyan,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OCTOBER 22 TRANSFORMATION OUTCOME",
                            color = LightGray,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$daysRemaining DAYS TO TARGET",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "22 OCT 2026",
                                color = ElectricBlue,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Circular Animated HUD Score Gauge & Main Details
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Score Circle Ring Left widget
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp),
                    colors = CardDefaults.cardColors(containerColor = CardGray),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "DAILY READY",
                            color = LightGray,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Box(contentAlignment = Alignment.Center) {
                            val ringColor = when {
                                todayScore >= 85 -> EmeraldGreen
                                todayScore >= 70 -> AmberWarning
                                else -> RedDanger
                            }
                            
                            CircularGauge(
                                score = todayScore.toFloat() / 100f,
                                strokeWidth = 10.dp,
                                color = ringColor,
                                modifier = Modifier.size(100.dp)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$todayScore%",
                                    color = Color.White,
                                    style = MaterialTheme.typography.displayLarge,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "SCORE",
                                    color = ringColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Weight Stats Right widget
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp),
                    colors = CardDefaults.cardColors(containerColor = CardGray),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "METRICS",
                                    color = LightGray,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp
                                )
                                Icon(Icons.Default.Speed, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(14.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = "${currentLog.weight} KG",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp
                            )
                            Text(
                                text = "CURRENT WEIGHT",
                                color = ElectricBlue,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp
                            )
                        }
                        
                        // Small stat items
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("TARGET WEIGHT", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                                Text("67.0 KG", color = Color.White, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("WEIGHT LOST", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                                Text("${String.format("%.1f", weightLost)} KG", color = EmeraldGreen, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("BODY FAT", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                                Text("${currentLog.bodyFat}%", color = NeonCyan, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Tesla-inspired Predictive Dashboard Model (Module 10 / Predictive Outcomes)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CarbonBlack),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PREDICTIVE OCT 22 FORECAST MODEL",
                            color = NeonCyan,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "Predict",
                            tint = ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${String.format("%.1f", projectedOctOutcome)} KG",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp
                            )
                            Text(
                                text = "PROJECTED OUTCOME",
                                color = LightGray,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp
                            )
                        }
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${String.format("%.0f", successProbability)}%",
                                color = if (successProbability >= 75) EmeraldGreen else AmberWarning,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp
                            )
                            Text(
                                text = "PROBABILITY OF SUCCESS",
                                color = LightGray,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Divider(color = CardGray)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Core Status Check",
                            tint = ElectricBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "STATUS: ${if (todayScore >= 80) "OPERATIONAL READY // OPTIMIZED" else "NOMINAL // PUSH WATER/PROTEIN BLOCKS"}",
                            color = if (todayScore >= 80) EmeraldGreen else AmberWarning,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Habit Quick Overview Checklist
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                border = BorderStroke(1.dp, CardGray),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = "TACTICAL Habit Loop STATUS",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HabitDot(
                            label = "WORKOUT",
                            active = currentLog.runDistance > 0.0 || currentLog.eveningWorkoutDuration > 0,
                            tint = EmeraldGreen
                        )
                        HabitDot(
                            label = "150G PROT",
                            active = currentLog.proteinIntake >= 150,
                            tint = NeonCyan
                        )
                        HabitDot(
                            label = "3L WATER",
                            active = currentLog.waterIntake >= 3000,
                            tint = ElectricBlue
                        )
                        HabitDot(
                            label = "7.5H SLEEP",
                            active = currentLog.sleepHours >= 7.5,
                            tint = Color.Magenta
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomMissionCompletionBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(18.dp)
            .background(CarbonBlack, shape = RoundedCornerShape(3.dp))
            .border(0.5.dp, LightGray.copy(alpha = 0.2f), shape = RoundedCornerShape(3.dp))
    ) {
        val spacing = 4f
        val blockWidth = (size.width - (14 * spacing)) / 15f
        val filledBlocks = (progress * 15f).toInt()
        
        for (i in 0 until 15) {
            val left = i * (blockWidth + spacing)
            val color = if (i < filledBlocks) {
                // Gradient feel
                if (i < 5) ElectricBlue else if (i < 11) NeonCyan else EmeraldGreen
            } else {
                Color(0xFF222226)
            }
            
            drawRect(
                color = color,
                topLeft = Offset(left, 0f),
                size = Size(blockWidth, size.height)
            )
        }
    }
}

@Composable
fun CircularGauge(
    score: Float, // 0f to 1f
    strokeWidth: androidx.compose.ui.unit.Dp,
    color: Color,
    modifier: Modifier
) {
    Canvas(modifier = modifier) {
        // Background ring
        drawCircle(
            color = Color(0xFF1F1F24),
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )
        // Foreground animated ring
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = score * 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun HabitDot(
    label: String,
    active: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(
                    if (active) tint else Color(0xFF202025),
                    shape = RoundedCornerShape(4.dp)
                )
                .border(
                    1.dp,
                    if (active) tint else LightGray.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (active) Color.White else DarkGray,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 8.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
        )
    }
}
