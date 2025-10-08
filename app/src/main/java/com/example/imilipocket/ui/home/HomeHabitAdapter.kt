package com.example.imilipocket.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.imilipocket.R
import com.example.imilipocket.data.Transaction

class HomeHabitAdapter(
    private val onHabitClick: (Transaction) -> Unit
) : ListAdapter<Transaction, HomeHabitAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.cardHabit)
        private val textName: TextView = itemView.findViewById(R.id.textHabitName)
        private val textTime: TextView = itemView.findViewById(R.id.textHabitTime)

        fun bind(habit: Transaction) {
            textName.text = habit.title
            
            // Extract time from category
            val categoryParts = habit.category.split(" - ")
            val time = if (categoryParts.size > 1) categoryParts.last() else "Evening"
            textTime.text = time
            
            cardView.setOnClickListener {
                onHabitClick(habit)
            }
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
