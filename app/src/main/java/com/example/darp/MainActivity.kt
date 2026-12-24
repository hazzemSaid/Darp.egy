package com.example.darp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.darp.core.sharedpreferences.OnboardingStore
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.darp.features.onboarding.presentation.view.OnboardingActivity

class MainActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(DarbApplication.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // First launch: show the onboarding flow once, then send the user home.
        if (!OnboardingStore(this).isOnboardingCompleted()) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Bind the bottom navigation bar to the graph's NavController.
        // Menu item IDs match destination IDs, so tab selection, back
        // stack, and saved tab state are handled by NavigationUI.
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.navHostFragment)
            as NavHostFragment
        val navController = navHostFragment.navController
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setupWithNavController(navController)

        // Red badge with the upcoming-session count on My Sessions
        // (prototype #mysessionsBadge).
        bottomNav.getOrCreateBadge(R.id.mySessionsFragment).apply {
            number = 2
            backgroundColor = ContextCompat.getColor(this@MainActivity, R.color.darb_red)
            setBadgeTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
            isVisible = true
        }

        // Show the bar only on the four tab destinations; pushed
        // screens (Session Details) replace it with their own CTA.
        val bottomNavContainer = findViewById<View>(R.id.bottomNavContainer)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            bottomNavContainer.visibility = when (destination.id) {
                R.id.homeFragment,
                R.id.mySessionsFragment,
                R.id.organizeFragment,
                R.id.profileFragment -> View.VISIBLE
                else -> View.GONE
            }
        }

        val navHost = findViewById<View>(R.id.navHostFragment)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            navHost.updatePadding(
                left = systemBars.left,
                top = systemBars.top,
                right = systemBars.right
            )
            bottomNavContainer.updatePadding(bottom = systemBars.bottom)
            insets
        }
    }
}
