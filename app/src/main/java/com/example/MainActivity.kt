package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    
    private val viewModel: Project22ViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var selectedTab by remember { mutableStateOf("HUD") } // "HUD", "TRAINING", "CHECKIN", "PHOTOS", "COACH"
                
                val currentLog by viewModel.currentLog.collectAsState()
                val currentMeasurement by viewModel.currentMeasurement.collectAsState()
                val allMeasurements by viewModel.allMeasurements.collectAsState()
                val allDailyLogs by viewModel.allLogs.collectAsState()
                val allAchievements by viewModel.allAchievements.collectAsState()
                val selectedDate by viewModel.selectedDate.collectAsState()

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepBlack),
                    topBar = {
                        Column(
                            modifier = Modifier
                                .background(CarbonBlack)
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .border(0.5.dp, ElectricBlue.copy(alpha = 0.15f))
                        ) {
                            // Top brand Header banner
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Adjust,
                                        contentDescription = null,
                                        tint = ElectricBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "PROJECT 22",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        letterSpacing = 2.sp
                                    )
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .background(ElectricBlue.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .border(0.5.dp, NeonCyan, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "STATUS: ACTIVE",
                                        color = NeonCyan,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            
                            // Horizontal Date browsing bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp, start = 16.dp, end = 16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.selectDate(shiftDate(selectedDate, -1)) },
                                    modifier = Modifier.size(28.dp).testTag("prev_date_btn")
                                ) {
                                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Prev Date", tint = NeonCyan, modifier = Modifier.size(14.dp))
                                }
                                
                                Spacer(modifier = Modifier.width(6.dp))
                                
                                Text(
                                    text = formatUIDate(selectedDate),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                Spacer(modifier = Modifier.width(6.dp))
                                
                                IconButton(
                                    onClick = { viewModel.selectDate(shiftDate(selectedDate, 1)) },
                                    modifier = Modifier.size(28.dp).testTag("next_date_btn")
                                ) {
                                    Icon(Icons.Default.ArrowForwardIos, contentDescription = "Next Date", tint = NeonCyan, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = CarbonBlack,
                            tonalElevation = 10.dp,
                            modifier = Modifier
                                .border(0.5.dp, ElectricBlue.copy(alpha = 0.15f))
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            val items = listOf(
                                NavigationItem("HUD", "CONSOLE", Icons.Default.Dashboard, "tab_hud"),
                                NavigationItem("TRAINING", "TRAIN", Icons.Default.FitnessCenter, "tab_train"),
                                NavigationItem("CHECKIN", "LOGS", Icons.Default.EditCalendar, "tab_logs"),
                                NavigationItem("PHOTOS", "SHRED", Icons.Default.Compare, "tab_photos"),
                                NavigationItem("COACH", "COACH", Icons.Default.SmartToy, "tab_coach")
                            )
                            
                            items.forEach { item ->
                                val isSelected = selectedTab == item.id
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = item.id },
                                    modifier = Modifier.testTag(item.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = if (isSelected) NeonCyan else DarkGray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            color = if (isSelected) Color.White else DarkGray,
                                            fontSize = 9.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = ElectricBlue.copy(alpha = 0.2f)
                                    )
                                )
                            }
                        }
                    },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DeepBlack)
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "TabTransition"
                        ) { targetTab ->
                            when (targetTab) {
                                "HUD" -> MissionControlScreen(
                                    currentLog = currentLog,
                                    viewModel = viewModel
                                )
                                "TRAINING" -> TrainingNutritionScreen(
                                    currentLog = currentLog,
                                    viewModel = viewModel
                                )
                                "CHECKIN" -> LogsAndBodyScreen(
                                    currentLog = currentLog,
                                    currentMeasurement = currentMeasurement,
                                    allMeasurements = allMeasurements,
                                    viewModel = viewModel
                                )
                                "PHOTOS" -> ProgressPhotosScreen(
                                    currentLog = currentLog,
                                    viewModel = viewModel
                                )
                                "COACH" -> AICoachScreen(
                                    currentLog = currentLog,
                                    allLogs = allDailyLogs,
                                    achievements = allAchievements,
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Calendar shifting date helpers e.g. "2026-06-13" to previous or next
    private fun shiftDate(dateStr: String, days: Int): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        try {
            val date = sdf.parse(dateStr) ?: return dateStr
            val cal = Calendar.getInstance().apply { time = date }
            cal.add(Calendar.DAY_OF_YEAR, days)
            val newDateStr = sdf.format(cal.time)
            // Constrain date range strictly within our mission parameters
            if (newDateStr < "2026-06-13") return "2026-06-13"
            if (newDateStr > "2026-10-22") return "2026-10-22"
            return newDateStr
        } catch (e: Exception) {
            return dateStr
        }
    }
    
    private fun formatUIDate(dateStr: String): String {
        val sdfSource = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sdfDest = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.US)
        try {
            val date = sdfSource.parse(dateStr) ?: return dateStr
            return sdfDest.format(date).uppercase()
        } catch (e: Exception) {
            return dateStr
        }
    }
}

data class NavigationItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)
