package com.progr3ss.habittracker.ui.splash

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.databinding.FragmentSplashBinding

class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SplashViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Simple scale and fade-in logo animation
        ObjectAnimator.ofFloat(binding.ivLogo, "alpha", 0f, 1f).apply {
            duration = 800
            start()
        }
        ObjectAnimator.ofFloat(binding.tvTitle, "alpha", 0f, 1f).apply {
            duration = 800
            start()
        }

        setupObservers()
        viewModel.checkAuthentication()
    }

    private fun setupObservers() {
        viewModel.destination.observe(viewLifecycleOwner) { destination ->
            if (destination != null) {
                viewModel.clearDestination()
                when (destination) {
                    SplashDestination.HOME -> {
                        findNavController().navigate(R.id.action_splashFragment_to_homeFragment)
                    }
                    SplashDestination.LOGIN -> {
                        findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
