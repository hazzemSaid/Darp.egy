package com.example.darp.features.onboarding.presentation.view

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.core.content.res.ResourcesCompat
import com.example.darp.R

/**
 * Cairo weights for the onboarding sections. Cairo via XML fontFamily is
 * ignored by the Material3 text appearances on-device, so the @font/cairo
 * family is loaded and its weights applied directly (static fallback files
 * below API 28).
 */
internal object OnboardingFonts {

    fun black(context: Context): Typeface? = typeface(context, 900, R.font.cairo_black)

    fun extraBold(context: Context): Typeface? = typeface(context, 800, R.font.cairo_extrabold)

    fun semiBold(context: Context): Typeface? = typeface(context, 600, R.font.cairo_semibold)

    private fun typeface(context: Context, weight: Int, fallbackRes: Int): Typeface? {
        val family = ResourcesCompat.getFont(context, R.font.cairo)
            ?: return ResourcesCompat.getFont(context, fallbackRes)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Typeface.create(family, weight, false)
        } else {
            ResourcesCompat.getFont(context, fallbackRes)
        }
    }
}
