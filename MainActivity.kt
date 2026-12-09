package com.ascend.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080D0A)
private val Panel = Color(0xFF121A15)
private val Green = Color(0xFF42E477)
private val Muted = Color(0xFF9BA99F)
private val Line = Color(0xFF26342B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AscendApp() }
    }
}

private data class Exercise(val name: String, val prescription: String, val category: String)
private val plans = mapOf(
    "Full body" to listOf(
        Exercise("Incline push-ups", "2–3 sets × 6–10 reps", "Push"),
        Exercise("Bodyweight squats", "2–3 sets × 8–12 reps", "Legs"),
        Exercise("Glute bridges", "2–3 sets × 10 reps", "Legs"),
        Exercise("Dead bug", "2 sets × 8 each side", "Core")
    ),
    "Upper body" to listOf(
        Exercise("Wall or incline push-ups", "2–3 sets × 6–10 reps", "Push"),
        Exercise("Backpack rows", "2–3 sets × 8–12 reps", "Pull"),
        Exercise("Shoulder taps", "2 sets × 8 each side", "Core")
    ),
    "Core" to listOf(
        Exercise("Dead bug", "2 sets × 8 each side", "Core"),
        Exercise("Bird dog", "2 sets × 8 each side", "Core"),
        Exercise("Knee plank", "2–3 holds × 15–25 sec", "Core")
    ),
    "Lower body" to listOf(
        Exercise("Bodyweight squats", "2–3 sets × 8–12 reps", "Legs"),
        Exercise("Reverse lunges", "2 sets × 6 each side", "Legs"),
        Exercise("Calf raises", "2–3 sets × 12 reps", "Legs")
    )
)

@Composable
fun AscendApp() {
    var tab by rememberSaveable { mutableStateOf("Today") }
    var plan by rememberSaveable { mutableStateOf("Full body") }
    var checked by rememberSaveable { mutableStateOf(setOf<String>()) }
    var rest by rememberSaveable { mutableIntStateOf(60) }
    var xp by rememberSaveable { mutableIntStateOf(120) }
    val exercises = plans[plan] ?: plans.getValue("Full body")

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Green, background = Bg, surface = Panel,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Muted) {
                    val destinations = listOf("Today", "Train", "Skills", "Progress")
                    destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = tab == destination,
                            onClick = { tab = destination },
                            icon = {
                                Icon(
                                    when (destination) {
                                        "Today" -> Icons.Default.Home
                                        "Train" -> Icons.Default.FitnessCenter
                                        "Skills" -> Icons.Default.EmojiEvents
                                        else -> Icons.Default.Insights
                                    }, contentDescription = destination
                                )
                            },
                            label = { Text(destination, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Green,
                                selectedTextColor = Green,
                                indicatorColor = Color(0xFF203B29),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ascend_logo),
                            contentDescription = "ASCEND logo",
                            modifier = Modifier.size(68.dp).clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("ASCEND", color = Green, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, letterSpacing = 2.sp)
                            Text("TRAIN • PROGRESS • ACHIEVE", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                        }
                    }
                }
                when (tab) {
                    "Today" -> {
                        item { Header("Your training starts here", "Begin at a level you can control. Quality reps come first.") }
                        item { SummaryCard(xp, checked.size, exercises.size) }
                        item { SectionLabel("TODAY'S PLAN") }
                        items(exercises, key = { it.name }) { exercise ->
                            ExerciseRow(exercise, checked.contains(exercise.name)) { isChecked ->
                                checked = if (isChecked) checked + exercise.name else checked - exercise.name
                                xp = (xp + if (isChecked) 10 else -10).coerceAtLeast(0)
                            }
                        }
                        item { RestTimer(rest, { rest = (rest - 5).coerceAtLeast(0) }, { rest = 60 }, { rest += 5 }) }
                        item { Text("Take rest days, stop if something hurts, and focus on controlled technique.", color = Muted, fontSize = 12.sp) }
                    }
                    "Train" -> {
                        item { Header("Choose your session", "Pick a simple routine and adjust it to your current ability.") }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                plans.keys.forEach { name ->
                                    val selected = plan == name
                                    OutlinedButton(
                                        onClick = { plan = name; checked = emptySet() },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) Color(0xFF183322) else Panel,
                                            contentColor = if (selected) Green else Color.White
                                        ),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Green else Line)
                                    ) {
                                        Text(name, modifier = Modifier.weight(1f))
                                        if (selected) Icon(Icons.Default.CheckCircle, null, tint = Green)
                                    }
                                }
                            }
                        }
                        item { SectionLabel("SESSION EXERCISES") }
                        items(exercises) { ExerciseRow(it, checked.contains(it.name)) { done ->
                            checked = if (done) checked + it.name else checked - it.name
                        } }
                    }
                    "Skills" -> {
                        item { Header("Build skills step by step", "Use easier progressions before attempting harder skills.") }
                        item { SkillCard("Push-up", "Foundation", "Wall → incline → knee → standard push-up", "Build steady, controlled reps.") }
                        item { SkillCard("Pull-up", "Beginner pathway", "Supported rows → assisted pull-up → pull-up", "Use a secure setup and controlled movement.") }
                        item { SkillCard("L-sit", "Core pathway", "Tucked support hold → one-leg extension → L-sit", "Practice short, comfortable holds.") }
                        item { SkillCard("Handstand", "Balance pathway", "Wall walk preparation → wall-supported hold", "Use a clear space and safe support.") }
                        item { SkillCard("Dip", "Strength pathway", "Incline push-up → support hold → assisted dip", "Only use stable parallel bars with supervision if needed.") }
                    }
                    else -> {
                        item { Header("Your progress", "Small, consistent sessions add up over time.") }
                        item { SummaryCard(xp, checked.size, exercises.size) }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("SESSION CHECKLIST", color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("${checked.size} / ${exercises.size} exercises checked", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    LinearProgressIndicator(
                                        progress = { if (exercises.isEmpty()) 0f else checked.size.toFloat() / exercises.size },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                        color = Green, trackColor = Line
                                    )
                                    Text("XP is a motivational counter for this app session. Your checked exercises reset when you change the plan or restart the app.", color = Muted, fontSize = 12.sp)
                                }
                            }
                        }
                        item { SectionLabel("TRAINING PRINCIPLES") }
                        item { TipCard("Consistency", "Choose a routine you can repeat comfortably.") }
                        item { TipCard("Technique", "Move with control instead of rushing repetitions.") }
                        item { TipCard("Recovery", "Rest between sessions and get enough sleep.") }
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 31.sp)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun SummaryCard(xp: Int, done: Int, total: Int) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("YOUR ASCENT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$xp", color = Green, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                Text(" XP", color = Muted, modifier = Modifier.padding(bottom = 6.dp))
                Spacer(Modifier.weight(1f))
                Text("LEVEL ${xp / 100 + 1}", color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            LinearProgressIndicator(
                progress = { (xp % 100) / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = Green, trackColor = Line
            )
            Text("$done of $total exercises completed in this session", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Green, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.4.sp)
}

@Composable
private fun ExerciseRow(exercise: Exercise, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(exercise.name, fontWeight = FontWeight.SemiBold, color = Color.White)
                Text(exercise.prescription, color = Muted, fontSize = 12.sp)
                Text(exercise.category.uppercase(), color = Green, fontSize = 9.sp, letterSpacing = 1.sp)
            }
            Checkbox(
                checked = checked,
                onCheckedChange = onChecked,
                colors = CheckboxDefaults.colors(checkedColor = Green, uncheckedColor = Muted, checkmarkColor = Bg)
            )
        }
    }
}

@Composable
private fun RestTimer(seconds: Int, minus: () -> Unit, reset: () -> Unit, plus: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("REST TIMER")
            Text("$seconds seconds", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = minus) { Text("−5 sec") }
                OutlinedButton(onClick = reset) { Text("Reset") }
                OutlinedButton(onClick = plus) { Text("+5 sec") }
            }
            Text("Set a comfortable rest interval between sets.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SkillCard(title: String, level: String, path: String, note: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(level.uppercase(), color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(path, color = Color.White, fontSize = 13.sp)
            Text(note, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun TipCard(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Green, fontWeight = FontWeight.Bold)
            Text(detail, color = Muted, fontSize = 12.sp)
        }
    }
}
