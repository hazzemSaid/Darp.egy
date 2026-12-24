package com.example.darp.features.organize.presentation.view

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.darp.R

/** Organize tab destination. Placeholder until the real form lands. */
class OrganizeFragment : Fragment(R.layout.fragment_tab_placeholder) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.tabPlaceholderTitle)
            .setText(R.string.nav_host)
        view.findViewById<TextView>(R.id.tabPlaceholderBody)
            .setText(R.string.host_empty_body)
    }
}
