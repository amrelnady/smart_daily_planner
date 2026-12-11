package com.example.mobile_project

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_project.ui.theme.*
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private fun minutesOf(t: String): Int {
    val p = t.split(":")
    return p[0].toInt() * 60 + p[1].toInt()
}

private fun formatFree(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        m == 0 -> "${h}h"
        h == 0 -> "${m}m"
        else -> "${h}h ${m}m"
    }
}

@Composable
fun ScheduleScreen(tasks: List<Task> = emptyList()) {
    val today = remember { LocalDate.now() }
    val weekStart = remember { today.minusDays((today.dayOfWeek.value % 7).toLong()) }
    val weekDays = remember { (0..6).map { weekStart.plusDays(it.toLong()) } }

    var selected by remember { mutableStateOf(today) }

    val dayTasks = tasks
        .filter { it.scheduledDate == selected.toString() && it.startTime != null && it.endTime != null }
        .sortedBy { it.startTime }

    val busyMinutes = dayTasks.sumOf { minutesOf(it.endTime!!) - minutesOf(it.startTime!!) }
    val freeMinutes = (14 * 60 - busyMinutes).coerceAtLeast(0)

    val monthLabel = "${today.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${today.year}"
    val selectedLabel = "${selected.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)}, " +
            "${selected.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${selected.dayOfMonth}"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("YOUR PLANNER", fontSize = 12.sp, color = TextGray)
                    Text("This Week", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
                Text(
                    monthLabel,
                    fontSize = 13.sp,
                    color = Primary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(BlueBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekDays.forEach { day ->
                    val isSelected = day == selected
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) Primary else Surface)
                            .clickable { selected = day }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                            fontSize = 12.sp,
                            color = if (isSelected) Color.White else TextGray
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${day.dayOfMonth}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else TextDark
                        )
                    }
                }
            }
        }

        item {
            Text(
                selectedLabel,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (dayTasks.isEmpty()) {
            item {
                Text("No tasks on this day.", fontSize = 14.sp, color = TextGray)
            }
        }

        items(dayTasks) { task ->
            EventCard(task)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBox("Tasks", "${dayTasks.size}", Modifier.weight(1f))
                StatBox("Completed", "${dayTasks.count { it.completed }}", Modifier.weight(1f))
                StatBox("Free time", formatFree(freeMinutes), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EventCard(task: Task) {
    val isFixed = task.type == TaskType.FIXED
    val bg = if (isFixed) GreenFixedBg else BlueBg
    val accent = if (isFixed) GreenFixed else Primary
    val kind = if (isFixed) "Fixed event" else "Flexible task"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text("${task.startTime} – ${task.endTime}", fontSize = 12.sp, color = TextGray)
        Spacer(Modifier.height(4.dp))
        Text(
            task.name + if (task.completed) "  ✓" else "",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Text("$kind · ${task.durationMinutes} min", fontSize = 12.sp, color = accent)
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .padding(14.dp)
    ) {
        Text(label, fontSize = 12.sp, color = TextGray)
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
    }
}