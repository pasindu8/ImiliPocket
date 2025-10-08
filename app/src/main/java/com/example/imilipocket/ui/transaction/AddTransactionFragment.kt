package com.example.imilipocket.ui.transaction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.imilipocket.R
import com.example.imilipocket.data.PreferenceManager
import com.example.imilipocket.data.Result
import com.example.imilipocket.data.Transaction
import com.example.imilipocket.databinding.FragmentAddTransactionBinding
import com.example.imilipocket.notification.HabitReminderManager
import java.util.UUID

class AddTransactionFragment : Fragment() {
    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AddTransactionViewModel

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
        
        val preferenceManager = PreferenceManager(requireContext())
        val factory = object : ViewModelProvider.NewInstanceFactory() {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AddTransactionViewModel(preferenceManager) as T
            }
        }
        viewModel = ViewModelProvider(this, factory).get(AddTransactionViewModel::class.java)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.apply {
            // Set default selections
            chipEveryday.isChecked = true
            chipEvening.isChecked = true
            radioIncome.isChecked = true
            
            // Setup category spinner
            val categories = resources.getStringArray(R.array.transaction_categories)
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerCategory.adapter = adapter
            
            // Setup time pickers
            editTextTime.setOnClickListener {
                showTimePicker(editTextTime)
            }
            
            editTextReminderTime.setOnClickListener {
                showTimePicker(editTextReminderTime)
            }
            
            // Color picker click listeners
            var selectedColor = "#5B4FFF" // Default purple
            
            colorPurple.setOnClickListener { selectedColor = "#5B4FFF" }
            colorDarkBlue.setOnClickListener { selectedColor = "#2C3E50" }
            colorPink.setOnClickListener { selectedColor = "#FF6B9D" }
            colorCyan.setOnClickListener { selectedColor = "#00BCD4" }
            colorGreen.setOnClickListener { selectedColor = "#4CAF50" }
            colorYellow.setOnClickListener { selectedColor = "#FFEB3B" }
            colorBlue.setOnClickListener { selectedColor = "#2196F3" }
            colorOrange.setOnClickListener { selectedColor = "#FF9800" }
            colorRed.setOnClickListener { selectedColor = "#F44336" }
            colorLightPink.setOnClickListener { selectedColor = "#FFB6C1" }

            buttonSave.setOnClickListener {
                saveTransaction()
            }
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
            false
        )
        timePickerDialog.show()
    }

    private fun saveTransaction() {
        binding.apply {
            val title = editTextTitle.text.toString()
            
            // Get selected repeat option
            val repeat = when {
                chipEveryday.isChecked -> "Everyday"
                chipWeekdays.isChecked -> "Sun, Tue, Fri"
                chipCustom.isChecked -> "Sat, Mon, Fri"
                else -> "Everyday"
            }
            
            // Get selected time
            val time = when {
                chipMorning.isChecked -> "Morning"
                chipAfternoon.isChecked -> "Afternoon"
                chipEvening.isChecked -> "Evening"
                else -> "Evening"
            }

            if (title.isBlank()) {
                editTextTitle.error = "Habit name is required"
                return
            }

            val transaction = Transaction(
                id = UUID.randomUUID().toString(),
                title = title,
                amount = 1.0, // Default amount for habit
                category = "$repeat - $time", // Store repeat and time info
                type = Transaction.Type.INCOME, // Default to good habit
                date = System.currentTimeMillis()
            )

            viewModel.addTransaction(transaction)
        }
    }

    private fun observeViewModel() {
        viewModel.saveResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Success -> {
                    Toast.makeText(requireContext(), "Transaction saved successfully", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is Result.Error -> {
                    Toast.makeText(requireContext(), "Error saving transaction: ${result.exception.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 