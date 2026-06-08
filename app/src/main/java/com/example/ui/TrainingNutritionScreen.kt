package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SportsGymnastics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyLogEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingNutritionScreen(
    currentLog: DailyLogEntity,
    viewModel: Project22ViewModel,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableStateOf("TRAINING") } // "TRAINING" or "NUTRITION"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        // Toggle Switch Tab Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .background(CarbonBlack, shape = RoundedCornerShape(8.dp))
                .border(0.5.dp, ElectricBlue.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { subTab = "TRAINING" },
                modifier = Modifier.weight(1f).testTag("train_subtab"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (subTab == "TRAINING") CardGray else Color.Transparent,
                    contentColor = if (subTab == "TRAINING") NeonCyan else LightGray
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Outlined.SportsGymnastics, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("TACTICAL TRAINING", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            
            Button(
                onClick = { subTab = "NUTRITION" },
                modifier = Modifier.weight(1f).testTag("nutri_subtab"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (subTab == "NUTRITION") CardGray else Color.Transparent,
                    contentColor = if (subTab == "NUTRITION") NeonCyan else LightGray
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Outlined.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("NUTRITION ENGINE", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (subTab == "TRAINING") {
            TrainingView(log = currentLog, viewModel = viewModel)
        } else {
            NutritionView(log = currentLog, viewModel = viewModel)
        }
    }
}

@Composable
fun TrainingView(
    log: DailyLogEntity,
    viewModel: Project22ViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 4.dp)
    ) {
        // Morning Cardiotraining (Running) Block
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "A. MORNING CARDIO FORCE DEPLOYMENT",
                            color = ElectricBlue,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // Distance
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("RUN DISTANCE (KM)", color = Color.White, style = MaterialTheme.typography.titleLarge, fontSize = 14.sp)
                            Text("Total mileage tracking", color = LightGray, style = MaterialTheme.typography.bodyMedium, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.updateLog(log.copy(runDistance = (log.runDistance - 0.5).coerceAtLeast(0.0))) }) {
                                Icon(Icons.Default.RemoveCircle, tint = ElectricBlue, contentDescription = null)
                            }
                            Text(
                                text = String.format("%.1f", log.runDistance),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.width(44.dp),
                                textAlign = TextAlign.Center
                            )
                            IconButton(onClick = { viewModel.updateLog(log.copy(runDistance = log.runDistance + 0.5)) }) {
                                Icon(Icons.Default.AddCircle, tint = ElectricBlue, contentDescription = null)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = CarbonBlack)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Run Type Selector
                    Text("CARDIO STRATEGY TYPE", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    val runTypes = listOf("Walk", "Jog", "Run", "Intervals", "Sprint", "Long Run")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        runTypes.forEach { type ->
                            val isSelected = log.runType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .background(
                                        if (isSelected) NeonCyan else CarbonBlack,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable { viewModel.updateLog(log.copy(runType = type)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) DeepBlack else Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Time duration & Pace (calculated)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f).background(CarbonBlack, shape = RoundedCornerShape(6.dp)).padding(10.dp)) {
                            Text("DURATION (MIN)", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("${log.runDuration / 60}m", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Row {
                                    Box(modifier = Modifier.size(24.dp).background(CardGray, RoundedCornerShape(4.dp)).clickable {
                                        viewModel.updateLog(log.copy(runDuration = (log.runDuration - 300).coerceAtLeast(0)))
                                    }, contentAlignment = Alignment.Center) {
                                        Text("-", color = Color.White, fontSize = 10.sp)
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(modifier = Modifier.size(24.dp).background(CardGray, RoundedCornerShape(4.dp)).clickable {
                                        viewModel.updateLog(log.copy(runDuration = log.runDuration + 300))
                                    }, contentAlignment = Alignment.Center) {
                                        Text("+", color = Color.White, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                        
                        Column(modifier = Modifier.weight(1f).background(CarbonBlack, shape = RoundedCornerShape(6.dp)).padding(10.dp)) {
                            Text("PACE SUMMARY", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            val durationMin = log.runDuration.toDouble() / 60.0
                            val pace = if (log.runDistance > 0) durationMin / log.runDistance else 0.0
                            Text(
                                text = if (pace > 0) String.format("%.2f m/km", pace) else "0.00",
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }

        // Evening Resistance Tactical Session
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "B. EVENING STRENGTH CALISTHENICS",
                            color = ElectricBlue,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // Muscle Counters
                    val exercises = listOf(
                        "Pushups" to log.eveningPushups,
                        "Squats" to log.eveningSquats,
                        "Lunges" to log.eveningLunges,
                        "Plank (sec)" to log.eveningPlank,
                        "Burpees" to log.eveningBurpees,
                        "Mountain Climbers" to log.eveningMountainClimbers,
                        "Leg Raises" to log.eveningLegRaises
                    )

                    exercises.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (name, value) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(CarbonBlack, shape = RoundedCornerShape(6.dp))
                                        .padding(10.dp)
                                ) {
                                    Column {
                                        Text(name.uppercase(), color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("$value", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Row {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .background(CardGray, RoundedCornerShape(4.dp))
                                                        .clickable {
                                                            viewModel.updateLog(decrementStrengthField(log, name))
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("-", color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .background(CardGray, RoundedCornerShape(4.dp))
                                                        .clickable {
                                                            viewModel.updateLog(incrementStrengthField(log, name))
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("+", color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = CarbonBlack)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Session Time & RPE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Workout duration inputs
                        Column(modifier = Modifier.weight(1f).background(CarbonBlack, shape = RoundedCornerShape(6.dp)).padding(10.dp)) {
                            Text("WORKOUT TIMING (MIN)", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("${log.eveningWorkoutDuration}m", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row {
                                    Box(modifier = Modifier.size(24.dp).background(CardGray, RoundedCornerShape(4.dp)).clickable {
                                        viewModel.updateLog(log.copy(eveningWorkoutDuration = (log.eveningWorkoutDuration - 5).coerceAtLeast(0)))
                                    }, contentAlignment = Alignment.Center) {
                                        Text("-", color = Color.White, fontSize = 10.sp)
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(modifier = Modifier.size(24.dp).background(CardGray, RoundedCornerShape(4.dp)).clickable {
                                        viewModel.updateLog(log.copy(eveningWorkoutDuration = log.eveningWorkoutDuration + 5))
                                    }, contentAlignment = Alignment.Center) {
                                        Text("+", color = Color.White, fontSize = 10.sp)
                                    }
                                }
                            }
                        }

                        // RPE Slider inputs
                        Column(modifier = Modifier.weight(1f).background(CarbonBlack, shape = RoundedCornerShape(6.dp)).padding(10.dp)) {
                            Text("RPE EFFORT LEVEL (1-10)", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("${log.eveningRpe}/10", color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Slider(
                                    value = log.eveningRpe.toFloat(),
                                    onValueChange = { viewModel.updateLog(log.copy(eveningRpe = it.toInt())) },
                                    valueRange = 1f..10f,
                                    modifier = Modifier.width(60.dp),
                                    colors = SliderDefaults.colors(thumbColor = EmeraldGreen, activeTrackColor = ElectricBlue)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun incrementStrengthField(log: DailyLogEntity, name: String): DailyLogEntity {
    return when (name) {
        "Pushups" -> log.copy(eveningPushups = log.eveningPushups + 5)
        "Squats" -> log.copy(eveningSquats = log.eveningSquats + 5)
        "Lunges" -> log.copy(eveningLunges = log.eveningLunges + 5)
        "Plank (sec)" -> log.copy(eveningPlank = log.eveningPlank + 10)
        "Burpees" -> log.copy(eveningBurpees = log.eveningBurpees + 2)
        "Mountain Climbers" -> log.copy(eveningMountainClimbers = log.eveningMountainClimbers + 10)
        "Leg Raises" -> log.copy(eveningLegRaises = log.eveningLegRaises + 5)
        else -> log
    }
}

private fun decrementStrengthField(log: DailyLogEntity, name: String): DailyLogEntity {
    return when (name) {
        "Pushups" -> log.copy(eveningPushups = (log.eveningPushups - 5).coerceAtLeast(0))
        "Squats" -> log.copy(eveningSquats = (log.eveningSquats - 5).coerceAtLeast(0))
        "Lunges" -> log.copy(eveningLunges = (log.eveningLunges - 5).coerceAtLeast(0))
        "Plank (sec)" -> log.copy(eveningPlank = (log.eveningPlank - 10).coerceAtLeast(0))
        "Burpees" -> log.copy(eveningBurpees = (log.eveningBurpees - 2).coerceAtLeast(0))
        "Mountain Climbers" -> log.copy(eveningMountainClimbers = (log.eveningMountainClimbers - 10).coerceAtLeast(0))
        "Leg Raises" -> log.copy(eveningLegRaises = (log.eveningLegRaises - 5).coerceAtLeast(0))
        else -> log
    }
}

@Composable
fun NutritionView(
    log: DailyLogEntity,
    viewModel: Project22ViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 4.dp)
    ) {
        // Macro Dashboard Core Indicators
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                border = BorderStroke(1.dp, LetNotchGlowElectricBlue(log)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "CORE METABOLIC ENGINES",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${log.caloriesIntake} kcal", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                            Text("CALORIES CONSUMED", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                        }
                        
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Target: 2200 kcal", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = (log.caloriesIntake.toFloat() / 2200f).coerceIn(0f, 1f),
                                modifier = Modifier.width(100.dp).height(6.dp),
                                color = ElectricBlue,
                                trackColor = CarbonBlack
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = CarbonBlack)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Protein target highlight row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${log.proteinIntake}g / 150g", color = if (log.proteinIntake >= 150) EmeraldGreen else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("PROTEIN INTAKE", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                        }
                        Row {
                            Box(modifier = Modifier.size(28.dp).background(CarbonBlack, RoundedCornerShape(4.dp)).clickable {
                                viewModel.updateLog(log.copy(proteinIntake = (log.proteinIntake - 10).coerceAtLeast(0), caloriesIntake = (log.caloriesIntake - 40).coerceAtLeast(0)))
                            }, contentAlignment = Alignment.Center) {
                                Text("-10g", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(modifier = Modifier.size(28.dp).background(CarbonBlack, RoundedCornerShape(4.dp)).clickable {
                                viewModel.updateLog(log.copy(proteinIntake = (log.proteinIntake + 10), caloriesIntake = log.caloriesIntake + 40))
                            }, contentAlignment = Alignment.Center) {
                                Text("+10g", color = NeonCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Water target highlight row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${log.waterIntake}ml / 3000ml", color = if (log.waterIntake >= 3000) ElectricBlue else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("WATER HYDRATION STATUS", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                        }
                        Row {
                            Box(modifier = Modifier.size(28.dp).background(CarbonBlack, RoundedCornerShape(4.dp)).clickable {
                                viewModel.updateLog(log.copy(waterIntake = (log.waterIntake - 250).coerceAtLeast(0)))
                            }, contentAlignment = Alignment.Center) {
                                Text("-250", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(modifier = Modifier.size(28.dp).background(CarbonBlack, RoundedCornerShape(4.dp)).clickable {
                                viewModel.updateLog(log.copy(waterIntake = log.waterIntake + 250))
                            }, contentAlignment = Alignment.Center) {
                                Text("+250", color = ElectricBlue, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Fast Load Preset Foods (Nutrition Logging preset buttons)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "TACTICAL MEAL LOGGER / PRESETS",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val presets = listOf(
                        Triple("3x Eggs Breakfast", 240, 20),
                        Triple("Grilled Chicken Breast", 320, 56),
                        Triple("Whey Protein Shake", 140, 25),
                        Triple("Ribeye Beef Slabs", 620, 48),
                        Triple("Canned Tuna Blocks", 120, 26),
                        Triple("Greek Yogurt Tub", 150, 15)
                    )

                    presets.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (label, cals, prot) ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(CarbonBlack, shape = RoundedCornerShape(6.dp))
                                        .border(0.5.dp, LightGray.copy(alpha = 0.1f), shape = RoundedCornerShape(6.dp))
                                        .clickable {
                                            viewModel.updateLog(log.copy(
                                                caloriesIntake = log.caloriesIntake + cals,
                                                proteinIntake = log.proteinIntake + prot
                                            ))
                                        }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(label, color = Color.White, maxLines = 1, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        Text("$cals Kcal | $prot g Prot", color = LightGray, fontSize = 8.sp)
                                    }
                                    Icon(Icons.Default.Add, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Other Macro inputs (Carbs, Fats, Fiber)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "SECONDARY MACRONUTRIENT FIELDS",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val rows = listOf(
                        Triple("Carbs", log.carbsIntake, { v: Int -> log.copy(carbsIntake = v) }),
                        Triple("Fats", log.fatsIntake, { v: Int -> log.copy(fatsIntake = v) }),
                        Triple("Fiber", log.fiberIntake, { v: Int -> log.copy(fiberIntake = v) })
                    )

                    rows.forEach { (name, value, updater) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(name.uppercase(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(30.dp).background(CarbonBlack, RoundedCornerShape(6.dp)).clickable {
                                    viewModel.updateLog(updater((value - 5).coerceAtLeast(0)))
                                }, contentAlignment = Alignment.Center) {
                                    Text("-5", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("${value}g", color = NeonCyan, fontWeight = FontWeight.Bold, modifier = Modifier.width(44.dp), textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(modifier = Modifier.size(30.dp).background(CarbonBlack, RoundedCornerShape(6.dp)).clickable {
                                    viewModel.updateLog(updater(value + 5))
                                }, contentAlignment = Alignment.Center) {
                                    Text("+5", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun LetNotchGlowElectricBlue(log: DailyLogEntity): Color {
    // If goals achieved, glow Emerald, else ElectricBlue
    return if (log.proteinIntake >= 150 && log.waterIntake >= 3000) EmeraldGreen.copy(alpha = 0.3f) else ElectricBlue.copy(alpha = 0.2f)
}
