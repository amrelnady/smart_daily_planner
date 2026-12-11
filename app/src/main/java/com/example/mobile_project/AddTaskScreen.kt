package com.example.mobile_project

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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

@Composable
fun AddTaskScreen(onSave: (Task) -> Unit = {}) {
    var name by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf(60) }
    var deadline by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var type by remember { mutableStateOf(TaskType.FLEXIBLE) }
    var from by remember { mutableStateOf("09:00") }
    var until by remember { mutableStateOf("22:00") }
    var split by remember { mutableStateOf(true) }
    var minSession by remember { mutableStateOf(60) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Surface,
        unfocusedContainerColor = Surface,
        focusedBorderColor = Primary,
        unfocusedBorderColor = BlueBg,
        focusedTextColor = TextDark,
        unfocusedTextColor = TextDark
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Create a task", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Text("Add details and let us find the best time.", fontSize = 14.sp, color = TextGray)
            }
        }

        item {
            Label("Task name")
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("e.g. Study Data Structures") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Label("Duration")
                    DropdownField(
                        text = formatMinutes(duration),
                        options = listOf(30, 60, 90, 120, 180),
                        optionLabel = { formatMinutes(it) },
                        onSelect = { duration = it }
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Label("Deadline")
                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it },
                        placeholder = { Text("2026-10-30") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Label("Priority")
            SegmentedRow(
                options = listOf("Low", "Medium", "High"),
                selectedIndex = priority.ordinal,
                onSelect = { priority = Priority.values()[it] }
            )
        }

        item {
            Label("Task type")
            SegmentedRow(
                options = listOf("Flexible", "Fixed time"),
                selectedIndex = type.ordinal,
                onSelect = { type = TaskType.values()[it] }
            )
        }

        item {
            Label("Allowed time")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = from,
                    onValueChange = { from = it },
                    label = { Text("From") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = until,
                    onValueChange = { until = it },
                    label = { Text("Until") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlueBg)
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Split into sessions", fontWeight = FontWeight.SemiBold, color = TextDark)
                        Text(
                            "Allow the task to be divided into smaller sessions.",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                    }
                    Checkbox(
                        checked = split,
                        onCheckedChange = { split = it },
                        colors = CheckboxDefaults.colors(checkedColor = Primary)
                    )
                }
                if (split) {
                    Spacer(Modifier.height(10.dp))
                    Text("Minimum session length", fontSize = 12.sp, color = TextGray)
                    Spacer(Modifier.height(4.dp))
                    DropdownField(
                        text = "$minSession minutes",
                        options = listOf(30, 45, 60, 90),
                        optionLabel = { "$it minutes" },
                        onSelect = { minSession = it }
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            Task(
                                name = name.trim(),
                                durationMinutes = duration,
                                deadlineDate = deadline.ifBlank { null },
                                priority = priority,
                                type = type,
                                allowedFrom = from,
                                allowedUntil = until,
                                splitIntoSessions = split,
                                minSessionMinutes = minSession
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Find the best time  →", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun formatMinutes(m: Int): String =
    when {
        m < 60 -> "$m min"
        m % 60 == 0 -> if (m == 60) "1 hour" else "${m / 60} hours"
        else -> "${m / 60}h ${m % 60}m"
    }

@Composable
private fun Label(text: String) {
    Text(
        text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextDark,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun SegmentedRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) Primary else Surface)
                    .border(1.dp, if (selected) Primary else BlueBg, RoundedCornerShape(14.dp))
                    .clickable { onSelect(index) }
            ) {
                Text(
                    label,
                    color = if (selected) Color.White else TextDark,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun DropdownField(
    text: String,
    options: List<Int>,
    optionLabel: (Int) -> String,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Surface)
                .border(1.dp, BlueBg, RoundedCornerShape(14.dp))
                .clickable { expanded = true }
                .padding(horizontal = 14.dp)
        ) {
            Text(text, color = TextDark, modifier = Modifier.weight(1f))
            Text("▾", color = TextGray)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}