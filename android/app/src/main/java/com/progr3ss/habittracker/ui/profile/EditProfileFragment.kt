package com.progr3ss.habittracker.ui.profile

import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.databinding.FragmentEditProfileBinding

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditProfileViewModel by viewModels()

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectImage(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        setupObservers()
        viewModel.loadProfile()
    }

    private fun setupListeners() {
        binding.btnChangePhoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnRemovePhoto.setOnClickListener {
            viewModel.photoChange = PhotoChange.Remove
            showPhoto()
        }

        binding.btnSave.setOnClickListener {
            val username = binding.etUsername.text?.toString()?.trim()
            if (username.isNullOrBlank()) {
                Toast.makeText(requireContext(), getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.save(username)
        }

        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupObservers() {
        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            binding.etUsername.setText(profile.username ?: "")
            binding.etEmail.setText(profile.email ?: "")
            showPhoto()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.pbLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
            binding.btnChangePhoto.isEnabled = !isLoading
            binding.btnRemovePhoto.isEnabled = !isLoading
        }

        viewModel.updateResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), getString(R.string.msg_profile_updated), Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure { exception ->
                Toast.makeText(requireContext(), exception.message ?: getString(R.string.msg_profile_update_failed), Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun selectImage(uri: Uri) {
        val mimeType = requireContext().contentResolver.getType(uri) ?: "image/jpeg"
        val bytes = requireContext().contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return
        viewModel.photoChange = PhotoChange.Replace(bytes, mimeType)
        showPhoto()
    }

    /** Shows the unsaved photo edit if there is one, otherwise the saved picture. */
    private fun showPhoto() {
        val bytes = when (val change = viewModel.photoChange) {
            is PhotoChange.Replace -> change.bytes
            PhotoChange.Remove -> null
            PhotoChange.None -> viewModel.profile.value?.profileImageBase64
                ?.let { Base64.decode(it, Base64.DEFAULT) }
        }
        binding.ivProfileImage.showProfileImage(bytes)
        binding.btnRemovePhoto.visibility = if (bytes != null) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
