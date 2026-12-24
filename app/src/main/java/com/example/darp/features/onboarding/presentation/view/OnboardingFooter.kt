package com.example.darp.features.onboarding.presentation.view

import android.graphics.Paint
import android.view.View
import android.widget.TextView
import com.example.darp.R
import com.google.android.material.button.MaterialButton

/** Onboarding footer (onboarding_footer.xml): primary CTA + sign-in link. */
internal class OnboardingFooter(root: View, onNext: () -> Unit, onSignIn: () -> Unit) {

    private val context = root.context
    val nextButton: MaterialButton = root.findViewById(R.id.nextButton)
    val signinButton: TextView = root.findViewById(R.id.signinButton)

    init {
        signinButton.paintFlags = signinButton.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        OnboardingFonts.black(context)?.let { nextButton.typeface = it }
        OnboardingFonts.extraBold(context)?.let { signinButton.typeface = it }
        nextButton.setOnClickListener { onNext() }
        signinButton.setOnClickListener { onSignIn() }
    }

    /** CTA label switches on the last slide. */
    fun applySlide(isLastSlide: Boolean) {
        nextButton.text = context.getString(
            if (isLastSlide) R.string.onboarding_browse_nearby else R.string.onboarding_next
        )
    }
}
