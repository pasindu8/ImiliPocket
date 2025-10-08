package com.example.imilipocket.ui.transactions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.imilipocket.R
import com.example.imilipocket.data.Transaction
import java.text.SimpleDateFormat
import java.util.*

class TransactionsAdapter(
    private val onEditClick: (Transaction) -> Unit,
    private val onDeleteClick: (Transaction) -> Unit,
    private val onCompleteClick: (Transaction) -> Unit,
    private val onMissClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionsAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.tvTitle)
        private val categoryTextView: TextView = itemView.findViewById(R.id.tvCategory)
        private val amountTextView: TextView = itemView.findViewById(R.id.tvAmount)
        private val dateTextView: TextView = itemView.findViewById(R.id.tvDate)
        private val typeIndicator: View = itemView.findViewById(R.id.viewTypeIndicator)
        private val completeButton: com.google.android.material.button.MaterialButton = itemView.findViewById(R.id.btnComplete)
        private val missButton: com.google.android.material.button.MaterialButton = itemView.findViewById(R.id.btnMiss)
        private val editButton: ImageButton = itemView.findViewById(R.id.btnEdit)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(transaction: Transaction) {
            titleTextView.text = transaction.title
            
            // Extract time from category (format: "Repeat - Time")
            val categoryParts = transaction.category.split(" - ")
            val time = if (categoryParts.size > 1) categoryParts[1] else "Evening"
            categoryTextView.text = categoryParts.getOrNull(0) ?: transaction.category
            
            // Display time instead of amount
            amountTextView.text = time
            dateTextView.text = formatDate(transaction.date)
            
            // Set color based on transaction type
            val colorRes = if (transaction.type == Transaction.Type.INCOME) R.color.green_500 else R.color.red_500
            typeIndicator.setBackgroundColor(ContextCompat.getColor(itemView.context, colorRes))
            
            // Set time text color (neutral color instead of green/red)
            amountTextView.setTextColor(ContextCompat.getColor(itemView.context, R.color.onBackground))
            
            completeButton.setOnClickListener { onCompleteClick(transaction) }
            missButton.setOnClickListener { onMissClick(transaction) }
            editButton.setOnClickListener { onEditClick(transaction) }
            deleteButton.setOnClickListener { onDeleteClick(transaction) }
        }

        private fun formatDate(date: Long): String {
            return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(date))
        }
    }

    private class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
} 