package com.example.imilipocket.ui.progress

import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.imilipocket.databinding.FragmentHabitProgressBinding

class HabitProgressFragment : Fragment() {
    
    private var _binding: FragmentHabitProgressBinding? = null
    private val binding get() = _binding!!
    
    private var isTimerRunning = false
    private var seconds = 0
    private var minutes = 0
    private var hours = 0
    
    // Target time for alarm (1 hour = 3600 seconds)
    private val targetSeconds = 3600 // Change this to your desired time
    private var mediaPlayer: MediaPlayer? = null
    
    private val handler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            seconds++
            if (seconds == 60) {
                seconds = 0
                minutes++
            }
            if (minutes == 60) {
                minutes = 0
                hours++
            }
            updateTimerDisplay()

            // Check if target time reached
            val totalSeconds = hours * 3600 + minutes * 60 + seconds
            if (totalSeconds >= targetSeconds) {
                playAlarm()
                stopTimer()
                markHabitAsCompleted()
            } else {
                handler.postDelayed(this, 1000)
            }
        }
    }
    
    private fun markHabitAsCompleted() {
        // Show completion message
        binding.textTimerSubtitle.text = "Habit completed! Great job! 🎉"
        
        // You can add logic here to update the habit in the database
        // This will automatically update the Daily Challenge progress to 100%
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitProgressBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        // Set default values
        binding.textHabitTitle.text = "STUDY\nTRAINING"
        binding.textMotivation.text = "You've already taken the hardest step,\nthere's very little left."
        binding.textTimer.text = "00:00:00"
        binding.textTimerSubtitle.text = "Click to start"
        binding.btnAction.text = "START"
    }
    
    private fun setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener {
            stopAlarm()
            findNavController().navigateUp()
        }
        
        // Action button
        binding.btnAction.setOnClickListener {
            if (mediaPlayer?.isPlaying == true) {
                // Stop alarm if playing
                stopAlarm()
                binding.btnAction.text = "START"
                binding.textTimerSubtitle.text = "Click to start"
                // Reset timer
                hours = 0
                minutes = 0
                seconds = 0
                updateTimerDisplay()
            } else if (isTimerRunning) {
                stopTimer()
            } else {
                startTimer()
            }
        }
    }
    
    private fun startTimer() {
        isTimerRunning = true
        binding.btnAction.text = "STOP"
        binding.textTimerSubtitle.text = "Keep going!"
        handler.post(timerRunnable)
    }
    
    private fun stopTimer() {
        isTimerRunning = false
        binding.btnAction.text = "RESUME"
        binding.textTimerSubtitle.text = "Paused"
        handler.removeCallbacks(timerRunnable)
    }
    
    private fun updateTimerDisplay() {
        val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
        binding.textTimer.text = timeString
    }
    
    private fun playAlarm() {
        try {
            // Use default alarm sound
            val alarmUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            
            mediaPlayer = MediaPlayer().apply {
                setDataSource(requireContext(), alarmUri)
                isLooping = true
                prepare()
                start()
            }
            
            // Update UI
            binding.btnAction.text = "STOP ALARM"
            binding.textTimerSubtitle.text = "Time's up! Great job!"
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun stopAlarm() {
        mediaPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            release()
        }
        mediaPlayer = null
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(timerRunnable)
        stopAlarm()
        _binding = null
    }
}
