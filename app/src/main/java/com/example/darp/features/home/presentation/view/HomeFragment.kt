package com.example.darp.features.home.presentation.view

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.darp.R

/**
 * Home destination (graph start). Placeholder until the real Home UI
 * lands in the next step; the button proves the
 * `action_home_to_details` graph action works.
 */
class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.placeholderDetailsButton).setOnClickListener {
            val navController = findNavController()
            if (navController.currentDestination?.id == R.id.homeFragment) {
                navController.navigate(
                    HomeFragmentDirections.actionHomeToDetails("run-zamalek")
                )
            }
        }
    }
}
