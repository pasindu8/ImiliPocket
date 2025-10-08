package com.example.imilipocket.ui.home

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.imilipocket.R
import com.example.imilipocket.data.PreferenceManager
import com.example.imilipocket.databinding.FragmentHomeBinding
import com.example.imilipocket.ui.transactions.TransactionsAdapter
import com.example.imilipocket.ui.transactions.TransactionsViewModel
import com.example.imilipocket.ui.transactions.TransactionsViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: TransactionsViewModel
    private lateinit var habitAdapter: HomeHabitAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModel
        val preferenceManager = PreferenceManager(requireContext())
        viewModel = ViewModelProvider(
            this,
            TransactionsViewModelFactory(preferenceManager, requireContext())
        ).get(TransactionsViewModel::class.java)
        
        setupUI()
        setupClickListeners()
        observeHabits()
    }
    
    private fun setupUI() {
        // Set current date
        val dateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        binding.textDate.text = "Today $currentDate"
        
        // Setup RecyclerView
        habitAdapter = HomeHabitAdapter { habit ->
            // Navigate to habit progress when clicked
            findNavController().navigate(R.id.action_navigation_dashboard_to_habitProgressFragment)
        }
        binding.recyclerViewHabits.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = habitAdapter
        }
        
        // Set default chip selection
        binding.chipEveryday.isChecked = true
        
        // Setup time filter chips
        binding.chipGroupTime.setOnCheckedChangeListener { _, checkedId ->
            filterHabitsByTime()
        }
    }
    
    private fun observeHabits() {
        viewModel.transactions.observe(viewLifecycleOwner) { habits ->
            filterHabitsByTime()
        }
    }
    
    private fun filterHabitsByTime() {
        val allHabits = viewModel.transactions.value ?: emptyList()
        
        // Get selected time filter
        val selectedTime = when (binding.chipGroupTime.checkedChipId) {
            R.id.chipEveryday -> null // Show all habits
            R.id.chipMorning -> "Morning"
            R.id.chipAfternoon -> "Afternoon"
            R.id.chipEvening -> "Evening"
            else -> null
        }
        
        // Filter habits by selected time
        val filteredHabits = if (selectedTime != null) {
            allHabits.filter { habit ->
                val categoryParts = habit.category.split(" - ")
                val habitTime = if (categoryParts.size > 1) categoryParts.last() else ""
                habitTime.equals(selectedTime, ignoreCase = true)
            }
        } else {
            allHabits // Show all habits when "Everyday" is selected
        }
        
        // Update RecyclerView with filtered habits
        habitAdapter.submitList(filteredHabits)
        
        // Update "All Day" count with filtered count
        binding.textAllDay.text = "All Day (${filteredHabits.size})"
    }
    
    private fun setupClickListeners() {
        // Daily Challenge card click
        binding.cardDailyChallenge.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_dashboard_to_challengeTrackerFragment)
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
