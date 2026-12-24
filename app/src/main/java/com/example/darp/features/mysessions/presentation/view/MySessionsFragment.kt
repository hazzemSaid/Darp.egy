package com.example.darp.features.mysessions.presentation.view

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.darp.R

/** My Sessions tab destination. Placeholder until the real screen lands. */
class MySessionsFragment : Fragment(R.layout.fragment_tab_placeholder) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.tabPlaceholderTitle)
            .setText(R.string.nav_my_sessions)
        view.findViewById<TextView>(R.id.tabPlaceholderBody)
            .setText(R.string.my_sessions_empty_upcoming_body)
    }
}
