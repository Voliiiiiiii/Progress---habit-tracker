package com.progr3ss.habittracker.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.databinding.FragmentEditScheduleBinding
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class EditScheduleFragment : Fragment() {

    private var _binding: FragmentEditScheduleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditScheduleViewModel by viewModels()
    private var scheduleId: Long = 0L

    private val statusOptions = listOf("Planned", "Completed", "Skipped")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        scheduleId = arguments?.getLong("scheduleId") ?: 0L

        setupStatusSpinner()
        setupListeners()
        setupObservers()

        viewModel.loadSchedule(scheduleId)
    }

    private fun setupStatusSpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            statusOptions
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = adapter
    }

    private fun updateTimeLabels() {
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val notSet = getString(R.string.value_not_set)
        binding.btnStartTime.text =
            getString(R.string.label_start_time, viewModel.startTime?.format(timeFormatter) ?: notSet)
        binding.btnEndTime.text =
            getString(R.string.label_end_time, viewModel.endTime?.format(timeFormatter) ?: notSet)
    }

    // Only the time of day changes, the schedule stays on its date
    private fun showTimePicker(current: LocalDateTime?, onPicked: (LocalDateTime) -> Unit) {
        val base = current ?: viewModel.startTime ?: return
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(base.hour)
            .setMinute(base.minute)
            .build()
        picker.addOnPositiveButtonClickListener {
            onPicked(base.withHour(picker.hour).withMinute(picker.minute))
            updateTimeLabels()
            updateDuration()
        }
        picker.show(childFragmentManager, "editTimePicker")
    }

    private fun updateDuration() {
        val start = viewModel.startTime ?: return
        val end = viewModel.endTime ?: return
        if (end.isAfter(start)) {
            binding.etDuration.setText(ChronoUnit.MINUTES.between(start, end).toString())
        }
    }

    private fun setupListeners() {
        binding.btnStartTime.setOnClickListener {
            showTimePicker(viewModel.startTime) { viewModel.startTime = it }
        }

        binding.btnEndTime.setOnClickListener {
            showTimePicker(viewModel.endTime) { viewModel.endTime = it }
        }

        binding.btnSave.setOnClickListener {
            val start = viewModel.startTime
            val end = viewModel.endTime
            if (start != null && end != null && !end.isAfter(start)) {
                Toast.makeText(requireContext(), getString(R.string.err_end_before_start), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            val startTime = start?.format(isoFormatter)
            val endTime = end?.format(isoFormatter)
            val duration = binding.etDuration.text?.toString()?.toIntOrNull()
            val statusIndex = binding.spinnerStatus.selectedItemPosition
            val status = statusOptions.getOrElse(statusIndex) { "Planned" }
            val notes = binding.etNotes.text?.toString()?.trim()

            viewModel.updateSchedule(
                scheduleId = scheduleId,
                startTime = startTime,
                endTime = endTime,
                durationMinutes = duration,
                status = status,
                notes = notes
            )
        }

        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupObservers() {
        viewModel.schedule.observe(viewLifecycleOwner) { schedule ->
            // Pre-fill fields with current values
            updateTimeLabels()
            binding.etDuration.setText(schedule.durationMinutes?.toString() ?: "")
            binding.etNotes.setText(schedule.notes ?: "")

            val statusIndex = statusOptions.indexOf(schedule.status ?: "Planned")
            if (statusIndex >= 0) binding.spinnerStatus.setSelection(statusIndex)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.pbLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }

        viewModel.updateResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), getString(R.string.msg_schedule_updated), Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure { exception ->
                Toast.makeText(requireContext(), exception.message ?: getString(R.string.msg_schedule_update_failed), Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
