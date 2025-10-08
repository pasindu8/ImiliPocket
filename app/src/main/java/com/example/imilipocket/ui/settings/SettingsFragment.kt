package com.example.imilipocket.ui.settings

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.imilipocket.R
import com.example.imilipocket.databinding.FragmentSettingsModernBinding
import com.example.imilipocket.data.PreferenceManager
import com.example.imilipocket.ui.auth.LoginActivity

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsModernBinding? = null
    private val binding get() = _binding!!
    private lateinit var preferenceManager: PreferenceManager
    private lateinit var viewModel: SettingsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsModernBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())
        viewModel = ViewModelProvider(this, SettingsViewModelFactory(preferenceManager))
            .get(SettingsViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        setupClickListeners()
        observeViewModel()
        
        // Set initial dark mode state
        binding.switchDarkMode.isChecked = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
    }

    private fun setupUI() {
        // Setup frequency spinner for reminder time
        val frequencies = listOf(
            getString(R.string.currency_usd), // Daily
            getString(R.string.currency_eur), // Weekly
            getString(R.string.currency_gbp), // Monthly
            getString(R.string.currency_jpy), // Custom
            getString(R.string.currency_inr), // Every 2 Days
            getString(R.string.currency_aud), // Every 3 Days
            getString(R.string.currency_cad), // Weekdays
            getString(R.string.currency_lkr)  // Weekends
        )
        
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            frequencies
        )
        
        binding.spinnerFrequency.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.apply {
            // Save Reminder button
            btnSaveReminder.setOnClickListener {
                Toast.makeText(requireContext(), "Reminder saved", Toast.LENGTH_SHORT).show()
            }
            
            // Backup button
            btnBackup.setOnClickListener {
                viewModel.backupData()
                Toast.makeText(requireContext(), getString(R.string.msg_backup_success), Toast.LENGTH_SHORT).show()
            }
            
            // Restore button
            btnRestore.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Restore Data")
                    .setMessage("Are you sure you want to restore data? This will replace your current data.")
                    .setPositiveButton("Restore") { _, _ ->
                        viewModel.restoreData()
                        Toast.makeText(requireContext(), getString(R.string.msg_restore_success), Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }

            // Dark Mode switch
            switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
                val mode = if (isChecked) {
                    AppCompatDelegate.MODE_NIGHT_YES
                } else {
                    AppCompatDelegate.MODE_NIGHT_NO
                }
                AppCompatDelegate.setDefaultNightMode(mode)
                Toast.makeText(requireContext(), "Dark mode ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
            }
            
            // Logout button
            btnLogout.setOnClickListener {
                showLogoutDialog()
            }
        }
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.logout))
            .setMessage(getString(R.string.logout_message))
            .setPositiveButton(getString(R.string.logout)) { _, _ ->
                performLogout()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }
    
    private fun performLogout() {
        // Clear login state
        val sharedPrefs = requireContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        sharedPrefs.edit().apply {
            putBoolean("is_logged_in", false)
            putBoolean("remember_me", false)
            remove("username")
            apply()
        }
        
        Toast.makeText(requireContext(), getString(R.string.logout_success), Toast.LENGTH_SHORT).show()
        
        // Navigate to login screen
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun observeViewModel() {
        // Implement the logic to observe the ViewModel
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 