package com.example.imilipocket.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Transaction(
    val id: String,
    val title: String,
    val amount: Double, // Represents streak count or target days
    val category: String,
    val type: Type, // INCOME = Good Habit, EXPENSE = Bad Habit
    val date: Long,
    val streak: Int = 0,
    val lastCompleted: Long? = null,
    val frequency: String = "Daily"
) : Parcelable {
    enum class Type {
        INCOME, // Good Habit
        EXPENSE // Bad Habit to break
    }
} 