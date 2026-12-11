package com.example.mobile_project

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_project.ui.theme.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private fun categoryColor(c: Category): Color = when (c) {
    Category.FOOD -> Primary
    Category.TRANSPORT -> OrangeFlex
    Category.ENTERTAINMENT -> GreenFixed
    Category.OTHER -> PurpleOther
}

private fun categoryName(c: Category): String = when (c) {
    Category.FOOD -> "Food"
    Category.TRANSPORT -> "Transport"
    Category.ENTERTAINMENT -> "Entertainment"
    Category.OTHER -> "Other"
}

private fun money(v: Double): String = "$" + String.format("%,.0f", v)

@Composable
fun ExpensesScreen(
    expenses: List<Expense> = emptyList(),
    onAdd: (Expense) -> Unit = {},
    onDelete: (Expense) -> Unit = {}
) {
    var showDialog by remember { mutableStateOf(false) }

    val today = LocalDate.now()
    val todayStr = today.toString()
    val monthPrefix = "%04d-%02d".format(today.year, today.monthValue)

    val monthExpenses = expenses.filter { it.date.startsWith(monthPrefix) }
    val todayTotal = expenses.filter { it.date == todayStr }.sumOf { it.amount }
    val monthTotal = monthExpenses.sumOf { it.amount }

    val shares: List<Pair<Category, Float>> = Category.values().map { c ->
        val sum = monthExpenses.filter { it.category == c }.sumOf { it.amount }
        c to (if (monthTotal == 0.0) 0f else (sum / monthTotal * 100).toFloat())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Expenses",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${today.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }} ${today.year}",
                        fontSize = 13.sp,
                        color = TextDark,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard("Today", money(todayTotal), Surface, Modifier.weight(1f))
                    SummaryCard("This Month", money(monthTotal), BlueBg, Modifier.weight(1f))
                }
            }

            item { DonutCard(shares, money(monthTotal)) }

            item {
                Text(
                    "Recent Transactions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }

            if (expenses.isEmpty()) {
                item { Text("No expenses yet. Tap + to add one.", fontSize = 14.sp, color = TextGray) }
            }

            items(expenses.take(20)) { expense ->
                TransactionRow(expense, onDelete)
            }
        }

        FloatingActionButton(
            onClick = { showDialog = true },
            containerColor = Primary,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Text("+", fontSize = 28.sp)
        }
    }

    if (showDialog) {
        AddExpenseDialog(
            onDismiss = { showDialog = false },
            onSave = {
                onAdd(it)
                showDialog = false
            }
        )
    }
}

@Composable
private fun AddExpenseDialog(onDismiss: () -> Unit, onSave: (Expense) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Category.FOOD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", fontSize = 13.sp, color = TextGray)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Category.values().forEach { c ->
                        val selected = c == category
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) BlueBg else Surface)
                                .clickable { category = c }
                                .padding(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(categoryColor(c))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(categoryName(c), color = TextDark)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = amount.toDoubleOrNull()
                if (value != null && value > 0) {
                    onSave(
                        Expense(
                            category = category,
                            amount = value,
                            date = LocalDate.now().toString(),
                            time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"))
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SummaryCard(label: String, value: String, bg: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(16.dp)
    ) {
        Text(label, fontSize = 13.sp, color = TextGray)
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextDark)
    }
}

@Composable
private fun DonutCard(shares: List<Pair<Category, Float>>, totalText: String) {
    val hasData = shares.any { it.second > 0f }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
            Canvas(modifier = Modifier.size(140.dp)) {
                val strokeWidth = 22.dp.toPx()
                val inset = strokeWidth / 2
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                if (!hasData) {
                    drawArc(
                        color = BlueBg,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )
                } else {
                    var startAngle = -90f
                    shares.forEach { (category, share) ->
                        if (share > 0f) {
                            val sweep = share / 100f * 360f
                            drawArc(
                                color = categoryColor(category),
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(totalText, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Text("This Month", fontSize = 11.sp, color = TextGray)
            }
        }

        Spacer(Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            shares.forEach { (category, share) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(categoryColor(category))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        categoryName(category),
                        fontSize = 14.sp,
                        color = TextDark,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${share.toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(expense: Expense, onDelete: (Expense) -> Unit) {
    val color = categoryColor(expense.category)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Surface)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.15f))
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(categoryName(expense.category), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
            Text("${expense.date}  ${expense.time}", fontSize = 12.sp, color = TextGray)
        }
        Text(
            money(expense.amount),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = RedExpense
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "✕",
            fontSize = 16.sp,
            color = TextGray,
            modifier = Modifier
                .clickable { onDelete(expense) }
                .padding(6.dp)
        )
    }
}