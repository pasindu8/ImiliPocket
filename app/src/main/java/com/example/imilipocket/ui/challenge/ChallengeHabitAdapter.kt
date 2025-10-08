package com.example.imilipocket.ui.challenge

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.imilipocket.R
import com.example.imilipocket.data.Transaction

class ChallengeHabitAdapter : ListAdapter<Transaction, ChallengeHabitAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_challenge_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textHabitName: TextView = itemView.findViewById(R.id.textHabitName)
        private val textHabitPercentage: TextView = itemView.findViewById(R.id.textHabitPercentage)
        private val progressHabit: ProgressBar = itemView.findViewById(R.id.progressHabit)
        private val textHabitTime: TextView = itemView.findViewById(R.id.textHabitTime)
        private val textHabitProgress: TextView = itemView.findViewById(R.id.textHabitProgress)

        fun bind(habit: Transaction) {
            textHabitName.text = habit.title
            
            // Extract time from category
            val categoryParts = habit.category.split(" - ")
            val time = if (categoryParts.size > 1) categoryParts.last() else "Evening"
            textHabitTime.text = time
            
            // Calculate progress (using amount as target days)
            val targetDays = habit.amount.toInt()
            val completedDays = (targetDays * 0.75).toInt() // Example: 75% completion
            val percentage = if (targetDays > 0) {
                ((completedDays.toFloat() / targetDays) * 100).toInt()
            } else {
                0
            }
            
            textHabitPercentage.text = "$percentage%"
            progressHabit.progress = percentage
            textHabitProgress.text = "$completedDays/$targetDays days"
        }
    }

    private class HabitDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
}
