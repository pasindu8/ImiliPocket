package com.example.imilipocket.ui.transactions

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.imilipocket.R
import com.example.imilipocket.data.Transaction
import com.example.imilipocket.databinding.FragmentTransactionsBinding
import com.example.imilipocket.data.PreferenceManager
import kotlinx.coroutines.launch

class TransactionsFragment : Fragment() {

    private lateinit var binding: FragmentTransactionsBinding
    private val viewModel: TransactionsViewModel by viewModels {
        TransactionsViewModelFactory(PreferenceManager(requireContext()), requireContext())
    }
    private lateinit var adapter: TransactionsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentTransactionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        if (isAdded && !isDetached) {
            viewModel.loadTransactions()
        }
    }

    private fun setupRecyclerView() {
        adapter = TransactionsAdapter(
            onEditClick = { transaction ->
                val action = TransactionsFragmentDirections
                    .actionNavigationTransactionsToEditTransactionFragment(transaction)
                findNavController().navigate(action)
            },
            onDeleteClick = { transaction ->
                showDeleteConfirmationDialog(transaction)
            },
            onCompleteClick = { transaction ->
                markHabitAsCompleted(transaction)
            },
            onMissClick = { transaction ->
                markHabitAsMissed(transaction)
            }
        )
        binding.recyclerViewTransactions.adapter = adapter
        binding.recyclerViewTransactions.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun setupClickListeners() {
        binding.fabAddTransaction.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_transactions_to_addTransactionFragment)
        }
    }

    private fun observeViewModel() {
        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
        }
    }

    private fun showDeleteConfirmationDialog(transaction: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.delete_habit))
            .setMessage(getString(R.string.delete_habit_message))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                viewModel.deleteTransaction(transaction)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
    
    private fun markHabitAsCompleted(transaction: Transaction) {
        // Update transaction type to INCOME (completed)
        val updatedTransaction = transaction.copy(type = Transaction.Type.INCOME)
        viewModel.updateTransaction(updatedTransaction)
        Toast.makeText(requireContext(), "Habit marked as completed! ✓", Toast.LENGTH_SHORT).show()
    }
    
    private fun markHabitAsMissed(transaction: Transaction) {
        // Update transaction type to EXPENSE (missed)
        val updatedTransaction = transaction.copy(type = Transaction.Type.EXPENSE)
        viewModel.updateTransaction(updatedTransaction)
        Toast.makeText(requireContext(), "Habit marked as missed ✗", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
} 