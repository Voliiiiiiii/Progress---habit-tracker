package com.progr3ss.habittracker.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.ScheduleResponse
import com.progr3ss.habittracker.databinding.FragmentHomeBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: HomeScheduleAdapter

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

        binding.tvDate.text = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))
        setupRecyclerView()
        setupListeners()
        setupObservers()
    }

    override fun onResume() {
        super.onResume()
        fetchTodaySchedules()
    }

    private fun setupRecyclerView() {
        adapter = HomeScheduleAdapter { schedule ->
            val bundle = bundleOf("scheduleId" to schedule.id)
            findNavController().navigate(R.id.action_homeFragment_to_scheduleDetailsFragment, bundle)
        }
        binding.rvSchedules.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSchedules.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnAddHabit.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addHabitFragment)
        }

        binding.btnCreateSchedule.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_createScheduleFragment)
        }
    }

    private fun setupObservers() {
        viewModel.schedules.observe(viewLifecycleOwner) { schedules ->
            if (!schedules.isNullOrEmpty()) {
                adapter.submitList(schedules)
                binding.tvEmpty.visibility = View.GONE
            } else {
                adapter.submitList(emptyList())
                binding.tvEmpty.visibility = View.VISIBLE
            }
            updateSummary(schedules.orEmpty())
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

    private fun updateSummary(schedules: List<ScheduleResponse>) {
        val completed = schedules.count { it.status == "Completed" }
        binding.tvSummary.text = getString(R.string.summary_completed, completed, schedules.size)
        binding.pbDay.progress = if (schedules.isEmpty()) 0 else completed * 100 / schedules.size
    }

    private fun fetchTodaySchedules() {
        val today = try {
            LocalDate.now().toString()
        } catch (_: Exception) {
            "2025-10-26"
        }
        viewModel.getScheduleByDay(today)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
