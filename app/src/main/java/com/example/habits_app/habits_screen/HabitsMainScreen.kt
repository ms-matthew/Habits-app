package com.example.habits_app.habits_screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

data class Habit(
    val id: Int,
    val name: String,
    val description: String,
    val isCompletedToday: Boolean = false,
    val streak: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsMainScreen(
    onAddHabit: () -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Sample habits data - replace with your ViewModel later
    var habits by remember {
        mutableStateOf(
            listOf(
                Habit(1, "Drink Water", "Drink 8 glasses of water", false, 5),
                Habit(2, "Exercise", "30 minutes of physical activity", true, 12),
                Habit(3, "Read Books", "Read for at least 20 minutes", false, 3),
                Habit(4, "Meditate", "10 minutes of meditation", true, 7)
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Habits") },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHabit,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Habit")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Daily Progress Card z animacją
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Today's Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val completedToday = habits.count { it.isCompletedToday }
                    val totalHabits = habits.size
                    val targetProgress = if (totalHabits > 0) completedToday.toFloat() / totalHabits else 0f

                    // Animowany postęp
                    val animatedProgress by animateFloatAsState(
                        targetValue = targetProgress,
                        animationSpec = tween(
                            durationMillis = 800,
                            easing = EaseOutCubic
                        ),
                        label = "progress_animation"
                    )

                    // Animowany kolor paska
                    val progressColor by animateColorAsState(
                        targetValue = when {
                            targetProgress >= 1f -> MaterialTheme.colorScheme.primary
                            targetProgress >= 0.7f -> Color(0xFF4CAF50) // Zielony
                            targetProgress >= 0.4f -> Color(0xFFFFC107) // Żółty
                            else -> MaterialTheme.colorScheme.outline
                        },
                        animationSpec = tween(durationMillis = 600),
                        label = "progress_color"
                    )

                    // Niestandardowy pasek postępu bez wystających końców
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(progressColor)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Animowany tekst
                    val animatedCompletedCount by animateIntAsState(
                        targetValue = completedToday,
                        animationSpec = tween(durationMillis = 600),
                        label = "completed_count"
                    )

                    Text(
                        text = "$animatedCompletedCount of $totalHabits habits completed",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    // Dodatkowe informacje z animacją
                    if (targetProgress >= 1f) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val celebrationAlpha by animateFloatAsState(
                            targetValue = if (targetProgress >= 1f) 1f else 0f,
                            animationSpec = tween(durationMillis = 1000),
                            label = "celebration_alpha"
                        )

                        Text(
                            text = "🎉 All habits completed today!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = celebrationAlpha),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Habits List
            if (habits.isEmpty()) {
                // Empty state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No habits yet",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add your first habit to get started!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(habits) { habit ->
                        HabitItem(
                            habit = habit,
                            onToggleComplete = { habitId ->
                                habits = habits.map {
                                    if (it.id == habitId) {
                                        it.copy(isCompletedToday = !it.isCompletedToday)
                                    } else it
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HabitItem(
    habit: Habit,
    onToggleComplete: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Animacja koloru karty
    val cardColor by animateColorAsState(
        targetValue = if (habit.isCompletedToday)
            MaterialTheme.colorScheme.secondaryContainer
        else
            MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 300),
        label = "card_color"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onToggleComplete(habit.id) }
            ) {
                // Animacja ikony
                val iconColor by animateColorAsState(
                    targetValue = if (habit.isCompletedToday)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 200),
                    label = "icon_color"
                )

                Icon(
                    imageVector = if (habit.isCompletedToday)
                        Icons.Default.CheckCircle
                    else
                        Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (habit.isCompletedToday) "Completed" else "Not completed",
                    tint = iconColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = habit.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Streak counter z animacją
            Column(
                horizontalAlignment = Alignment.End
            ) {
                val streakScale by animateFloatAsState(
                    targetValue = if (habit.isCompletedToday) 1.1f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "streak_scale"
                )

                Text(
                    text = "${habit.streak}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = MaterialTheme.typography.titleLarge.fontSize * streakScale
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "streak",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}