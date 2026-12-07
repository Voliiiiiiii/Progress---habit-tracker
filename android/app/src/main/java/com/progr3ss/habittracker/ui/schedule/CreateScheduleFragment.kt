package com.progr3ss.habittracker.ui.schedule

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.HabitResponse
import com.progr3ss.habittracker.databinding.FragmentCreateScheduleBinding
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class CreateScheduleFragment : Fragment() {

    private var _binding: FragmentCreateScheduleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreateScheduleViewModel by viewModels()
    private var habitList: List<HabitResponse> = emptyList()

    // Spinner options. "selected_days" is not a server value, it picks the weekdays endpoint
    private val repeatPatterns = listOf("none", "daily", "weekdays", "weekends", "selected_days")
    private val repeatLabels = listOf(
        R.string.repeat_none,
        R.string.repeat_daily,
        R.string.repeat_weekdays,
        R.string.repeat_weekends,
        R.string.repeat_selected_days
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRepeatPatternSpinner()
        updateDateTimeLabels()
        setupListeners()
        setupObservers()

        // Runs again after returning from Add Habit, so a new habit shows up
        viewModel.loadHabits()
    }

    private fun setupRepeatPatternSpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            repeatLabels.map { getString(it) }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRepeatPattern.adapter = adapter

        binding.spinnerRepeatPattern.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateVisibleFields(repeatPatterns[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // A date only applies to one-off schedules, recurring ones start from today
    private fun updateVisibleFields(pattern: String) {
        binding.btnStartDate.visibility = if (pattern == "none") View.VISIBLE else View.GONE
        binding.tvStartsToday.visibility = if (pattern == "none") View.GONE else View.VISIBLE
        binding.layoutSelectedDays.visibility = if (pattern == "selected_days") View.VISIBLE else View.GONE
        binding.tilRepeatDays.visibility =
            if (pattern == "none" || pattern == "selected_days") View.GONE else View.VISIBLE
    }

    private fun updateDateTimeLabels() {
        val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        binding.btnStartDate.text = getString(R.string.label_date, viewModel.startDate.format(dateFormatter))
        binding.btnStartTime.text = getString(R.string.label_start_time_tile, viewModel.startTime.format(timeFormatter))
    }

    private fun setupListeners() {
        binding.btnStartDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnStartTime.setOnClickListener {
            showTimePicker()
        }

        binding.btnNewHabit.setOnClickListener {
            findNavController().navigate(R.id.action_createScheduleFragment_to_addHabitFragment)
        }

        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnCreateSchedule.setOnClickListener {
            createSchedule()
        }
    }

    private fun showDatePicker() {
        val date = viewModel.startDate
        // DatePickerDialog counts months from 0
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                viewModel.startDate = LocalDate.of(year, month + 1, day)
                updateDateTimeLabels()
            },
            date.year,
            date.monthValue - 1,
            date.dayOfMonth
        ).show()
    }

    private fun showTimePicker() {
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(viewModel.startTime.hour)
            .setMinute(viewModel.startTime.minute)
            .build()
        picker.addOnPositiveButtonClickListener {
            viewModel.startTime = LocalTime.of(picker.hour, picker.minute)
            updateDateTimeLabels()
        }
        picker.show(childFragmentManager, "startTimePicker")
    }

    private fun createSchedule() {
        val habitId = habitList.getOrNull(binding.spinnerHabit.selectedItemPosition)?.id
        if (habitId == null) {
            showToast(getString(R.string.err_no_habit))
            return
        }

        val durationMinutes = binding.etDuration.text?.toString()?.toIntOrNull() ?: 0
        if (durationMinutes <= 0) {
            showToast(getString(R.string.err_invalid_duration))
            return
        }

        val notes = binding.etNotes.text?.toString()?.trim()

        when (val pattern = repeatPatterns[binding.spinnerRepeatPattern.selectedItemPosition]) {
            "none" -> viewModel.createCustomSchedule(habitId, durationMinutes, notes)

            "selected_days" -> {
                val daysOfWeek = getSelectedDays()
                if (daysOfWeek.isEmpty()) {
                    showToast(getString(R.string.err_no_days))
                    return
                }
                val numberOfWeeks = binding.etNumberOfWeeks.text?.toString()?.toIntOrNull() ?: 0
                if (numberOfWeeks < 1) {
                    showToast(getString(R.string.err_invalid_weeks))
                    return
                }
                viewModel.createWeekdaySchedules(habitId, durationMinutes, daysOfWeek, numberOfWeeks, notes)
            }

            else -> {
                val repeatDays = binding.etRepeatDays.text?.toString()?.toIntOrNull() ?: 0
                if (repeatDays < 1) {
                    showToast(getString(R.string.err_invalid_repeat_days))
                    return
                }
                viewModel.createRecurringSchedule(habitId, durationMinutes, pattern, repeatDays, notes)
            }
        }
    }

    // 1=Monday ... 6=Saturday. Sunday is sent as 0, not the documented 7,
    // because the server matches these against JavaScript's getDay()
    private fun getSelectedDays(): List<Int> {
        val dayChips = listOf(
            binding.chipMonday to 1,
            binding.chipTuesday to 2,
            binding.chipWednesday to 3,
            binding.chipThursday to 4,
            binding.chipFriday to 5,
            binding.chipSaturday to 6,
            binding.chipSunday to 0
        )
        return dayChips.filter { it.first.isChecked }.map { it.second }
    }

    private fun setupObservers() {
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            habitList = habits
            val habitNames = habits.map { it.name }
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                habitNames
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerHabit.adapter = adapter
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.pbLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnCreateSchedule.isEnabled = !isLoading
        }

        viewModel.createScheduleResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                showToast(getString(R.string.msg_schedule_created))
                findNavController().popBackStack()
            }.onFailure { exception ->
                showToast(exception.message ?: getString(R.string.msg_schedule_create_failed))
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
