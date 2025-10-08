package com.example.imilipocket.ui.challenge

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.imilipocket.data.PreferenceManager
import com.example.imilipocket.databinding.FragmentChallengeTrackerBinding
import com.example.imilipocket.ui.transactions.TransactionsViewModel
import com.example.imilipocket.ui.transactions.TransactionsViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

class ChallengeTrackerFragment : Fragment() {
    
    private var _binding: FragmentChallengeTrackerBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: TransactionsViewModel
    private lateinit var adapter: ChallengeHabitAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChallengeTrackerBinding.inflate(inflater, container, false)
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
        // Set current date and time
        val dateFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val currentDate = Date()
        
        binding.textCurrentDate.text = dateFormat.format(currentDate)
        binding.textCurrentTime.text = timeFormat.format(currentDate)
        
        // Setup RecyclerView
        adapter = ChallengeHabitAdapter()
        binding.recyclerViewTodayHabits.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ChallengeTrackerFragment.adapter
        }
        
        // Set day count (you can calculate this based on start date)
        binding.textDayCount.text = "15"
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }
    
    private fun observeHabits() {
        viewModel.transactions.observe(viewLifecycleOwner) { habits ->
            adapter.submitList(habits)
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
