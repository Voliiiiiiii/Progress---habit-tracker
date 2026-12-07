package com.progr3ss.habittracker

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.progr3ss.habittracker.data.local.ThemeManager
import com.progr3ss.habittracker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val localNetworkPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                Toast.makeText(this, R.string.msg_local_network_denied, Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Before super.onCreate so the first frame already uses the chosen theme
        ThemeManager(this).applySavedTheme()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()

        requestLocalNetworkPermission()

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNavView.setupWithNavController(navController)

        // The graph starts at Splash, which is gone by now, so tabs have to pop back to Home
        // themselves or they pile up on the back stack
        val tabOptions = NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setPopUpTo(R.id.homeFragment, false)
            .build()
        binding.bottomNavView.setOnItemSelectedListener { item ->
            navController.navigate(item.itemId, null, tabOptions)
            true
        }

        // Show BottomNav only on top-level destinations
        val topLevelDestinations = setOf(R.id.homeFragment, R.id.habitsFragment, R.id.profileFragment)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id in topLevelDestinations) {
                binding.bottomNavView.visibility = View.VISIBLE
            } else {
                binding.bottomNavView.visibility = View.GONE
            }
        }
    }

    // The app draws edge to edge, so keep content clear of the system bars and keyboard
    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    // Android 17+ blocks connections to a server on the local network until the user allows it.
    // The name is spelled out because compileSdk 35 has no constant for it
    private fun requestLocalNetworkPermission() {
        if (Build.VERSION.SDK_INT >= 37) {
            localNetworkPermission.launch("android.permission.ACCESS_LOCAL_NETWORK")
        }
    }
}
