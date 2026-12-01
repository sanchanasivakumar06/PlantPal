package com.plantpal.app.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.plantpal.app.PlantPalApp
import com.plantpal.app.R
import com.plantpal.app.databinding.FragmentSettingsBinding
import com.plantpal.app.notifications.ReminderWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * SettingsFragment: Allows configuring daily care reminders, temperature unit,
 * clearing SQLite history, and viewing project build info.
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as PlantPalApp
        val store = app.settingsStore

        lifecycleScope.launch {
            val remindersOn = store.remindersEnabled.first()
            binding.switchReminders.isChecked = remindersOn

            val unit = store.tempUnit.first()
            if (unit == "°F") {
                binding.rbFahrenheit.isChecked = true
            } else {
                binding.rbCelsius.isChecked = true
            }
        }

        binding.switchReminders.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                store.setRemindersEnabled(isChecked)
                if (isChecked) {
                    ReminderWorker.scheduleDailyReminder(requireContext())
                    Toast.makeText(requireContext(), "Daily reminders active", Toast.LENGTH_SHORT).show()
                } else {
                    ReminderWorker.cancelReminder(requireContext())
                    Toast.makeText(requireContext(), "Reminders paused", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.rgUnits.setOnCheckedChangeListener { _, checkedId ->
            lifecycleScope.launch {
                if (checkedId == R.id.rbFahrenheit) {
                    store.setTempUnit("°F")
                } else {
                    store.setTempUnit("°C")
                }
            }
        }

        binding.cardClearHistory.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Clear Scan History")
                .setMessage("Are you sure you want to permanently delete all local diagnosis scans?")
                .setPositiveButton("Clear All") { _, _ ->
                    lifecycleScope.launch {
                        app.plantRepository.clearHistory()
                        Toast.makeText(requireContext(), "Scan history cleared", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
