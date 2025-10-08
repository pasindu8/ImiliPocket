package com.example.imilipocket.ui.transactions

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.example.imilipocket.R
import com.example.imilipocket.data.Transaction
import com.example.imilipocket.databinding.FragmentTransactionsBinding
import com.example.imilipocket.data.PreferenceManager
import com.example.imilipocket.databinding.FragmentAddTransactionBinding
import com.example.imilipocket.notification.HabitReminderManager
import kotlinx.coroutines.launch

class AddTransactionFragment : Fragment() {
    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddTransactionViewModel by viewModels {
        AddTransactionViewModelFactory(PreferenceManager(requireContext()))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupUI() {
        // Set default selections
        binding.chipEveryday.isChecked = true
        binding.chipEvening.isChecked = true
        binding.radioIncome.isChecked = true
        
        // Setup category spinner
        val categories = resources.getStringArray(R.array.transaction_categories)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
        
        // Setup time picker
        binding.editTextTime.setOnClickListener {
            showTimePicker(binding.editTextTime)
        }
        
        // Setup reminder time picker
        binding.editTextReminderTime.setOnClickListener {
            showTimePicker(binding.editTextReminderTime)
        }
        
        // Color picker click listeners
        var selectedColor = "#5B4FFF" // Default purple
        val colorViews = listOf(
            binding.colorPurple, binding.colorDarkBlue, binding.colorPink,
            binding.colorCyan, binding.colorGreen, binding.colorYellow,
            binding.colorBlue, binding.colorOrange, binding.colorRed,
            binding.colorLightPink
        )
        
        fun selectColor(selectedView: View, color: String) {
            // Reset all colors to unselected
            colorViews.forEach { it.setBackgroundResource(R.drawable.color_circle_unselected) }
            // Set selected color with border
            selectedView.setBackgroundResource(R.drawable.color_circle_selected)
            selectedColor = color
        }
        
        binding.colorPurple.setOnClickListener { selectColor(it, "#5B4FFF") }
        binding.colorDarkBlue.setOnClickListener { selectColor(it, "#2C3E50") }
        binding.colorPink.setOnClickListener { selectColor(it, "#FF6B9D") }
        binding.colorCyan.setOnClickListener { selectColor(it, "#00BCD4") }
        binding.colorGreen.setOnClickListener { selectColor(it, "#4CAF50") }
        binding.colorYellow.setOnClickListener { selectColor(it, "#FFEB3B") }
        binding.colorBlue.setOnClickListener { selectColor(it, "#2196F3") }
        binding.colorOrange.setOnClickListener { selectColor(it, "#FF9800") }
        binding.colorRed.setOnClickListener { selectColor(it, "#F44336") }
        binding.colorLightPink.setOnClickListener { selectColor(it, "#FFB6C1") }
        
        // Set default selection (purple)
        binding.colorPurple.setBackgroundResource(R.drawable.color_circle_selected)
    }

    private fun setupClickListeners() {
        binding.buttonSave.setOnClickListener {
            saveTransaction()
        }
    }
    
    private fun showTimePicker(editText: com.google.android.material.textfield.TextInputEditText) {
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        val minute = calendar.get(java.util.Calendar.MINUTE)
        
        val timePickerDialog = android.app.TimePickerDialog(
            requireContext(),
            { _, selectedHour, selectedMinute ->
                val timeString = String.format("%02d:%02d %s", 
                    if (selectedHour > 12) selectedHour - 12 else if (selectedHour == 0) 12 else selectedHour,
                    selectedMinute,
                    if (selectedHour >= 12) "PM" else "AM"
                )
                editText.setText(timeString)
            },
            hour,
            minute,
            false // 12-hour format
        )
        timePickerDialog.show()
    }

    private fun observeViewModel() {
        viewModel.saveResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is AddTransactionViewModel.SaveResult.Success -> {
                    Toast.makeText(requireContext(), "Transaction saved successfully", Toast.LENGTH_SHORT).show()
                    if (isAdded && !isDetached) {
                        findNavController().navigateUp()
                    }
                }
                is AddTransactionViewModel.SaveResult.Error -> {
                    Snackbar.make(binding.root, result.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun saveTransaction() {
        val title = binding.editTextTitle.text.toString()
        val targetDaysText = binding.editTextAmount.text.toString()
        val category = binding.spinnerCategory.selectedItem.toString()
        val selectedTime = binding.editTextTime.text.toString()
        val duration = binding.editTextDuration.text.toString()
        
        // Get selected type
        val type = when (binding.radioGroupType.checkedRadioButtonId) {
            R.id.radioIncome -> Transaction.Type.INCOME
            R.id.radioExpense -> Transaction.Type.EXPENSE
            else -> Transaction.Type.INCOME
        }
        
        // Get selected repeat option
        val repeat = when {
            binding.chipEveryday.isChecked -> "Everyday"
            binding.chipWeekdays.isChecked -> "Sun, Tue, Fri"
            binding.chipCustom.isChecked -> "Sat, Mon, Fri"
            else -> "Everyday"
        }
        
        // Get selected time
        val time = when {
            binding.chipMorning.isChecked -> "Morning"
            binding.chipAfternoon.isChecked -> "Afternoon"
            binding.chipEvening.isChecked -> "Evening"
            else -> "Evening"
        }

        if (title.isBlank()) {
            binding.editTextTitle.error = "Habit name is required"
            return
        }

        val targetDays = targetDaysText.toDoubleOrNull() ?: 30.0
        val fullCategory = "$category - $repeat - $time"
        
        // Schedule reminder if reminder time is set, otherwise use habit time
        val reminderTime = binding.editTextReminderTime.text.toString()
        val timeToUse = if (reminderTime.isNotEmpty()) reminderTime else selectedTime
        
        if (timeToUse.isNotEmpty()) {
            scheduleHabitReminder(title, duration, timeToUse)
        }
        
        viewModel.addTransaction(title, targetDays, fullCategory, type)
    }
    
    private fun scheduleHabitReminder(habitName: String, duration: String, timeString: String) {
        try {
            // Parse time (e.g., "09:00 AM")
            val timeParts = timeString.split(":")
            val hour = timeParts[0].toInt()
            val minutePart = timeParts[1].split(" ")
            val minute = minutePart[0].toInt()
            val amPm = minutePart[1]
            
            val hour24 = if (amPm == "PM" && hour != 12) hour + 12 else if (amPm == "AM" && hour == 12) 0 else hour
            
            val reminderManager = HabitReminderManager(requireContext())
            val habitId = System.currentTimeMillis() // Use timestamp as unique ID
            
            reminderManager.scheduleReminder(habitId, habitName, duration, hour24, minute)
            
            Toast.makeText(requireContext(), "Reminder set for $timeString", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 