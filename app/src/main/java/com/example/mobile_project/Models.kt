package com.example.mobile_project

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Priority { LOW, MEDIUM, HIGH }
enum class TaskType { FLEXIBLE, FIXED }
enum class Category { FOOD, TRANSPORT, ENTERTAINMENT, OTHER }

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val durationMinutes: Int,
    val deadlineDate: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val type: TaskType = TaskType.FLEXIBLE,
    val allowedFrom: String = "09:00",
    val allowedUntil: String = "22:00",
    val splitIntoSessions: Boolean = false,
    val minSessionMinutes: Int = 60,
    val scheduledDate: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val completed: Boolean = false
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: Category,
    val amount: Double,
    val date: String,
    val time: String
)