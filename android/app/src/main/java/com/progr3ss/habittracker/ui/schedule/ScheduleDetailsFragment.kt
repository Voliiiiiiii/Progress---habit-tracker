package com.progr3ss.habittracker.ui.schedule

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.UpdateScheduleRequest
import com.progr3ss.habittracker.data.repository.ScheduleRepository
import com.progr3ss.habittracker.databinding.FragmentScheduleDetailsBinding
import com.progr3ss.habittracker.utils.CategoryIcons
import com.progr3ss.habittracker.utils.DateFormats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.format.DateTimeFormatter

class ScheduleDetailsFragment : Fragment() {

    private var _binding: FragmentScheduleDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScheduleDetailsViewModel by viewModels()
    private lateinit var progressAdapter: ProgressAdapter
    private var currentScheduleId: Long = 0L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentScheduleId = arguments?.getLong("scheduleId") ?: 0L

        setupRecyclerView()
        setupListeners()
        setupObservers()
    }

    override fun onResume() {
        super.onResume()
        if (currentScheduleId != 0L) {
            viewModel.loadScheduleDetails(currentScheduleId)
        }
    }

    private fun setupRecyclerView() {
        progressAdapter = ProgressAdapter()
        binding.rvActivity.layoutManager = LinearLayoutManager(requireContext())
        binding.rvActivity.adapter = progressAdapter
    }

    private fun setupListeners() {
        binding.btnAddProgress.setOnClickListener {
            val bundle = bundleOf("scheduleId" to currentScheduleId)
            findNavController().navigate(R.id.action_scheduleDetailsFragment_to_addProgressFragment, bundle)
        }

        binding.btnEditSchedule.setOnClickListener {
            val bundle = bundleOf("scheduleId" to currentScheduleId)
            findNavController().navigate(R.id.action_scheduleDetailsFragment_to_editScheduleFragment, bundle)
        }

        binding.btnEditNotes.setOnClickListener {
            binding.tilEditNotes.visibility = View.VISIBLE
            binding.layoutNotesActions.visibility = View.VISIBLE
            // From the data, so the "no notes" placeholder is never copied into the field
            binding.etEditNotes.setText(viewModel.schedule.value?.notes.orEmpty())
        }

        binding.btnCancelNotes.setOnClickListener {
            binding.tilEditNotes.visibility = View.GONE
            binding.layoutNotesActions.visibility = View.GONE
        }

        binding.btnSaveNotes.setOnClickListener {
            val newNotes = binding.etEditNotes.text?.toString()?.trim()
            saveNotesInline(newNotes)
        }

        binding.btnDeleteSchedule.setOnClickListener {
            confirmAndDeleteSchedule()
        }
    }

    private fun setupObservers() {
        viewModel.schedule.observe(viewLifecycleOwner) { item ->
            val habit = item.habit
            binding.tvHabitName.text = habit?.name ?: getString(R.string.title_schedule_details)
            binding.tvDescription.text = habit?.description ?: getString(R.string.msg_no_description)
            binding.tvGoal.text = getString(R.string.goal_value, habit?.goal.orEmpty())
            binding.tvGoal.visibility = if (habit?.goal.isNullOrBlank()) View.GONE else View.VISIBLE

            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
            val startTimeStr = item.startTime?.format(timeFormatter) ?: ""
            val endTimeStr = item.endTime?.format(timeFormatter) ?: ""
            val timeText = getString(R.string.time_range, startTimeStr, endTimeStr)
            val durationText = item.durationMinutes?.let { getString(R.string.duration_minutes, it) }
            binding.tvTimeAndDuration.text = listOfNotNull(timeText, durationText).joinToString("  •  ")
            binding.tvDate.text = DateFormats.formatDay(item.date).orEmpty()

            val statusStr = item.status ?: "Planned"
            binding.tvStatus.text = statusStr
            val statusColorRes = when (statusStr) {
                "Completed" -> R.color.color_status_completed
                "Skipped" -> R.color.color_status_skipped
                else -> R.color.color_status_planned
            }
            binding.tvStatus.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), statusColorRes)
            )

            binding.tvNotes.text = if (!item.notes.isNullOrBlank()) item.notes else getString(R.string.msg_no_notes)

            // Category Icon
            val iconRes = CategoryIcons.getIconRes(habit?.category)
            binding.ivIcon.setImageResource(iconRes)

            // Submit activity progress entries
            progressAdapter.submitList(item.progress.orEmpty())
            binding.tvNoActivity.visibility = if (item.progress.isNullOrEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.progressPercent.observe(viewLifecycleOwner) { percent ->
            binding.pbProgress.progress = percent
            binding.tvProgressPercent.text = getString(R.string.percent_value, percent)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.pbLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun saveNotesInline(newNotes: String?) {
        val repository = ScheduleRepository(requireContext())
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                repository.updateSchedule(currentScheduleId, UpdateScheduleRequest(notes = newNotes))
                withContext(Dispatchers.Main) {
                    binding.tilEditNotes.visibility = View.GONE
                    binding.layoutNotesActions.visibility = View.GONE
                    viewModel.loadScheduleDetails(currentScheduleId)
                    Toast.makeText(requireContext(), getString(R.string.msg_notes_updated), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), getString(R.string.msg_notes_failed, e.message.orEmpty()), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun confirmAndDeleteSchedule() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                deleteSchedule()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun deleteSchedule() {
        val repository = ScheduleRepository(requireContext())
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = repository.deleteSchedule(currentScheduleId)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), getString(R.string.msg_schedule_deleted), Toast.LENGTH_SHORT).show()
                        findNavController().popBackStack()
                    } else {
                        Toast.makeText(requireContext(), getString(R.string.msg_delete_failed_code, response.code()), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), e.message ?: getString(R.string.msg_delete_failed), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
