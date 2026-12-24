package com.example.darp.features.profile.presentation.view

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.darp.R

/** Profile tab destination. Placeholder until the real screen lands. */
class ProfileFragment : Fragment(R.layout.fragment_tab_placeholder) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.tabPlaceholderTitle)
            .setText(R.string.nav_account)
        view.findViewById<TextView>(R.id.tabPlaceholderBody)
            .setText(R.string.profile_setup_lede)
    }
}
