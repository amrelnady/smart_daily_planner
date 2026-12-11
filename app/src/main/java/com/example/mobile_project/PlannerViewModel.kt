package com.example.mobile_project

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlannerViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)

    val tasks: StateFlow<List<Task>> = db.taskDao().allTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<Expense>> = db.expenseDao().allExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTask(task: Task) {
        viewModelScope.launch {
            val existing = tasks.value
            val scheduled = scheduleTask(task, existing) ?: task
            db.taskDao().insert(scheduled)
        }
    }

    fun toggleCompleted(task: Task) {
        viewModelScope.launch { db.taskDao().update(task.copy(completed = !task.completed)) }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { db.taskDao().delete(task) }
    }

    fun addExpense(expense: Expense) {
        viewModelScope.launch { db.expenseDao().insert(expense) }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { db.expenseDao().delete(expense) }
    }
}