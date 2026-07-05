package com.example.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val dueDate: String, // YYYY-MM-DD
    val dueTime: String, // HH:MM
    val priority: String, // High, Medium, Low
    val category: String, // Personal, Work, Study, etc.
    val isCompleted: Boolean = false,
    val progress: Int = 0, // 0 to 100
    val subtasksJson: String = "[]", // List of subtasks as JSON
    val tags: String = "", // Comma-separated tags
    val colorLabel: String = "", // Hex or color name
    val isArchived: Boolean = false
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val folder: String = "All",
    val tags: String = "", // Comma-separated tags
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val date: String, // YYYY-MM-DD
    val time: String, // HH:MM
    val type: String, // Meeting, Birthday, Holiday, Medicine, Reminder
    val reminderMinutes: Int = 15
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = "Health", // Exercise, Water, Study, Coding, etc.
    val streak: Int = 0,
    val completionRate: Float = 0f,
    val lastCompletedDate: String = "" // YYYY-MM-DD
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // Long-term, Short-term
    val targetDate: String, // YYYY-MM-DD
    val progress: Int = 0, // 0 to 100
    val milestonesJson: String = "[]", // Milestones as JSON
    val motivation: String = ""
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val description: String,
    val amount: Double,
    val type: String, // Income, Expense
    val category: String, // Food, Shopping, Finance, Study, etc.
    val date: String // YYYY-MM-DD
)

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double = 0.0,
    val quantity: Int = 1,
    val isCompleted: Boolean = false,
    val category: String = "Grocery"
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val ambientSound: String = "None"
)
