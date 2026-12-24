package com.example.darp.features.onboarding.presentation.view

import android.view.View
import android.widget.ScrollView
import android.widget.TextView
import com.example.darp.R
import com.google.android.material.chip.Chip

/** Onboarding slide copy + feature chips (onboarding_copy.xml). */
internal class OnboardingCopy(root: View) {

    private val context = root.context
    private val textScroll: ScrollView = root as ScrollView
    private val kickerRow: View = root.findViewById(R.id.kickerRow)
    private val kickerText: TextView = root.findViewById(R.id.kickerText)
    private val titleText: TextView = root.findViewById(R.id.titleText)
    private val bodyText: TextView = root.findViewById(R.id.bodyText)
    private val featGroup: View = root.findViewById(R.id.featGroup)
    private val featChips: List<Chip> = listOf(
        root.findViewById(R.id.featChip1),
        root.findViewById(R.id.featChip2),
        root.findViewById(R.id.featChip3)
    )

    init {
        OnboardingFonts.black(context)?.let { titleText.typeface = it }
        OnboardingFonts.extraBold(context)?.let { extraBold ->
            kickerText.typeface = extraBold
            featChips.forEach { it.typeface = extraBold }
        }
        OnboardingFonts.semiBold(context)?.let { bodyText.typeface = it }
    }

    fun bind(slide: OnboardingSlide) {
        kickerText.text = context.getString(slide.kickerRes)
        titleText.text = context.getString(slide.titleRes)
        bodyText.text = context.getString(slide.bodyRes)
        slide.feats.forEachIndexed { i, feat ->
            featChips.getOrNull(i)?.apply {
                setChipIconResource(feat.iconRes)
                text = context.getString(feat.labelRes)
            }
        }
        textScroll.scrollTo(0, 0)
    }

    /** Staggered entrance for kicker, title, body, and chips. */
    fun playEntrance(animated: Boolean) {
        OnboardingAnimations.rise(kickerRow, delayMs = 300, offsetDp = 8f, durationMs = 300, land = false, animated = animated)
        OnboardingAnimations.rise(titleText, delayMs = 380, offsetDp = 18f, durationMs = 520, land = true, animated = animated)
        OnboardingAnimations.rise(bodyText, delayMs = 480, offsetDp = 12f, durationMs = 420, land = false, animated = animated)
        OnboardingAnimations.rise(featGroup, delayMs = 560, offsetDp = 10f, durationMs = 400, land = false, animated = animated)
    }
}
