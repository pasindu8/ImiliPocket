package com.example.imilipocket.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date
import java.util.UUID

@Parcelize
data class Transaction(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double, // Represents streak count or target days
    val category: String,
    val date: Date,
    val type: TransactionType, // INCOME = Good Habit, EXPENSE = Bad Habit
    val streak: Int = 0,
    val lastCompleted: Date? = null,
    val frequency: String = "Daily"
) : Parcelable {
    companion object {
        const val HEALTH = "Health"
        const val FITNESS = "Fitness"
        const val PRODUCTIVITY = "Productivity"
        const val LEARNING = "Learning"
        const val MINDFULNESS = "Mindfulness"
        const val SOCIAL = "Social"
        const val FINANCE = "Finance"
        const val CREATIVITY = "Creativity"
        const val SELF_CARE = "Self-Care"
        const val NUTRITION = "Nutrition"
        const val SLEEP = "Sleep"
        const val READING = "Reading"
        const val OTHER = "Other"
    }
}

enum class TransactionType {
    INCOME, EXPENSE // INCOME = Good Habit, EXPENSE = Bad Habit to break
} 