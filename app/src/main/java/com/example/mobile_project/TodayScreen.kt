package com.example.mobile_project

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_project.ui.theme.*

data class TimelineItem(
    val startHour: String,
    val title: String,
    val timeRange: String,
    val type: TaskType,
    val completed: Boolean = false,
    val note: String? = null,
    val task: Task? = null
)

@Composable
fun TodayScreen(
    tasks: List<Task> = emptyList(),
    onAddTask: () -> Unit = {},
    onToggle: (Task) -> Unit = {},
    onDelete: (Task) -> Unit = {}
) {
    val timelineItems = tasks
        .sortedBy { it.startTime ?: "99:99" }
        .map {
            TimelineItem(
                startHour = it.startTime ?: "--:--",
                title = it.name,
                timeRange = if (it.startTime != null && it.endTime != null)
                    "${it.startTime} – ${it.endTime}"
                else "${it.durationMinutes} min",
                type = it.type,
                completed = it.completed,
                task = it
            )
        }
    val doneCount = tasks.count { it.completed }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp, top = 48.dp, bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        "Good morning 👋",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        "Let's make today productive.",
                        fontSize = 14.sp,
                        color = TextGray
                    )
                }
            }

            item { ProgressCard(done = doneCount, total = tasks.size) }

            item {
                Text(
                    "Today's timeline",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (timelineItems.isEmpty()) {
                item {
                    Text(
                        "No tasks yet. Add your first task!",
                        fontSize = 14.sp,
                        color = TextGray
                    )
                }
            }

            items(timelineItems) { item ->
                TimelineRow(item, onToggle, onDelete)
            }
        }

        Button(
            onClick = onAddTask,
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("+  Add new task", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ProgressCard(done: Int, total: Int) {
    val progress = if (total == 0) 0f else done.toFloat() / total

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Today's progress", fontSize = 13.sp, color = TextGray)
            Text(
                "$done of $total tasks",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Primary
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Primary,
                trackColor = BlueBg
            )
        }
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(56.dp),
                color = Primary,
                trackColor = BlueBg,
                strokeWidth = 5.dp
            )
            Text(
                "${(progress * 100).toInt()}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }
    }
}

@Composable
fun TimelineRow(
    item: TimelineItem,
    onToggle: (Task) -> Unit = {},
    onDelete: (Task) -> Unit = {}
) {
    val isFixed = item.type == TaskType.FIXED
    val dotColor = if (isFixed) GreenFixed else OrangeFlex
    val badgeBg = if (isFixed) GreenFixedBg else OrangeFlexBg
    val badgeText = item.note ?: if (isFixed) "Fixed" else "Flexible"

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            item.startHour,
            fontSize = 13.sp,
            color = TextDark,
            modifier = Modifier.width(44.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Surface)
                .padding(start = 6.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.completed,
                onCheckedChange = { item.task?.let(onToggle) },
                colors = CheckboxDefaults.colors(checkedColor = Primary)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.completed) TextGray else TextDark,
                    textDecoration = if (item.completed) TextDecoration.LineThrough else null
                )
                Text(item.timeRange, fontSize = 12.sp, color = TextGray)
            }
            Text(
                badgeText,
                fontSize = 12.sp,
                color = dotColor,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "✕",
                fontSize = 16.sp,
                color = TextGray,
                modifier = Modifier
                    .clickable { item.task?.let(onDelete) }
                    .padding(6.dp)
            )
        }
    }
}