package com.progr3ss.habittracker.ui.progress

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.progr3ss.habittracker.databinding.FragmentAddProgressBinding
import java.time.LocalDate

class AddProgressFragment : Fragment() {

    private var _binding: FragmentAddProgressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddProgressViewModel by viewModels()
    private var scheduleId: Long = 0L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        scheduleId = arguments?.getLong("scheduleId") ?: 0L

        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            val loggedMinutes = binding.etLoggedMinutes.text?.toString()?.toIntOrNull()
            val notes = binding.etNotes.text?.toString()?.trim()
            val isCompleted = binding.cbCompleted.isChecked
            val today = LocalDate.now().toString()

            viewModel.createProgress(
                scheduleId = scheduleId,
                date = today,
                loggedTime = loggedMinutes,
                notes = if (notes.isNullOrBlank()) null else notes,
                isCompleted = isCompleted
            )
        }

        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.pbLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }

        viewModel.addProgressResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), getString(com.progr3ss.habittracker.R.string.msg_progress_saved), Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure { exception ->
                Toast.makeText(requireContext(), exception.message ?: getString(com.progr3ss.habittracker.R.string.msg_progress_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
