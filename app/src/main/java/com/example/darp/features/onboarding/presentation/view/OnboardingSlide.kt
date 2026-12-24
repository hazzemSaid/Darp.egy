package com.example.darp.features.onboarding.presentation.view

/** One onboarding slide's content: hero, copy, and feature chips. */
internal data class OnboardingSlide(
    val imageRes: Int,
    val imageCdRes: Int,
    val kickerRes: Int,
    val titleRes: Int,
    val bodyRes: Int,
    val feats: List<OnboardingFeat>
)

internal data class OnboardingFeat(val iconRes: Int, val labelRes: Int)
