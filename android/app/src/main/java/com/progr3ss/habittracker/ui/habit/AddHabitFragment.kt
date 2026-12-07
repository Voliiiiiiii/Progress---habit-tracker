package com.progr3ss.habittracker.ui.habit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.HabitCategory
import com.progr3ss.habittracker.databinding.FragmentAddHabitBinding

class AddHabitFragment : Fragment() {

    private var _binding: FragmentAddHabitBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddHabitViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddHabitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        setupObservers()

        viewModel.loadCategories()
    }

    private fun setupListeners() {
        binding.btnCreateHabit.setOnClickListener {
            val name = binding.etHabitName.text?.toString()?.trim().orEmpty()
            val description = binding.etDescription.text?.toString()?.trim()
            val goal = binding.etGoal.text?.toString()?.trim().orEmpty()

            if (name.isEmpty() || goal.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.err_habit_name_goal), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // The placeholder row (and an empty spinner) yields null
            val category = binding.spinnerCategory.selectedItem as? HabitCategory
            if (category == null) {
                Toast.makeText(requireContext(), getString(R.string.err_select_category), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.createHabit(name, description, category.id, goal)
        }
    }

    private fun setupObservers() {
        viewModel.categories.observe(viewLifecycleOwner) { categories ->
            binding.spinnerCategory.adapter = CategoryAdapter(requireContext(), listOf(null) + categories)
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

        viewModel.createHabitResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), getString(R.string.msg_habit_created), Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure { exception ->
                Toast.makeText(requireContext(), exception.message ?: getString(R.string.msg_habit_create_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
