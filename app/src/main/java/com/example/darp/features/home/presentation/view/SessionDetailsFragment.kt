package com.example.darp.features.home.presentation.view

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.darp.R

/**
 * Session Details destination, pushed from Home with a `sessionId`
 * argument. Placeholder until the real details screen lands.
 */
class SessionDetailsFragment : Fragment(R.layout.fragment_session_details) {

    private val args: SessionDetailsFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.detailsPlaceholderSessionId).text =
            getString(R.string.details_placeholder_session_id, args.sessionId)
        view.findViewById<Button>(R.id.detailsPlaceholderBackButton).setOnClickListener {
            findNavController().navigateUp()
        }
    }
}
