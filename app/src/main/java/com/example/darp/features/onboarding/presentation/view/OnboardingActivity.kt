package com.example.darp.features.onboarding.presentation.view

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.provider.Settings
import android.view.MotionEvent
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.darp.DarbApplication
import com.example.darp.MainActivity
import com.example.darp.R
import com.example.darp.core.sharedpreferences.OnboardingStore
import org.maplibre.android.MapLibre

/**
 * Three-screen welcome flow. This activity is only the coordinator: it owns
 * the current slide, swipe navigation, section wiring, and lifecycle
 * forwarding. Each layout section's views and behaviour live in its own
 * class:
 *  - [OnboardingMapHero] (onboarding_hero.xml — MapTiler map, slides 1–2)
 *  - [OnboardingCopy]    (onboarding_copy.xml)
 *  - [OnboardingDots]    (onboarding_dots.xml)
 *  - [OnboardingFooter]  (onboarding_footer.xml)
 */
class OnboardingActivity : AppCompatActivity() {

    private val slides = listOf(
        OnboardingSlide(
            imageRes = R.drawable.onboarding_hero_friends,
            imageCdRes = R.string.onboarding_slide_1_image_cd,
            kickerRes = R.string.onboarding_slide_1_kicker,
            titleRes = R.string.onboarding_slide_1_title,
            bodyRes = R.string.onboarding_slide_1_body,
            feats = listOf(
                OnboardingFeat(R.drawable.ic_ob_run, R.string.onboarding_slide_1_feat_1),
                OnboardingFeat(R.drawable.ic_ob_levels, R.string.onboarding_slide_1_feat_2),
                OnboardingFeat(R.drawable.ic_ob_tag, R.string.onboarding_slide_1_feat_3)
            )
        ),
        OnboardingSlide(
            imageRes = R.drawable.onboarding_hero_run,
            imageCdRes = R.string.onboarding_slide_2_image_cd,
            kickerRes = R.string.onboarding_slide_2_kicker,
            titleRes = R.string.onboarding_slide_2_title,
            bodyRes = R.string.onboarding_slide_2_body,
            feats = listOf(
                OnboardingFeat(R.drawable.ic_ob_eye, R.string.onboarding_slide_2_feat_1),
                OnboardingFeat(R.drawable.ic_ob_checkin, R.string.onboarding_slide_2_feat_2),
                OnboardingFeat(R.drawable.ic_ob_bolt, R.string.onboarding_slide_2_feat_3)
            )
        ),
        OnboardingSlide(
            imageRes = R.drawable.onboarding_hero_cycle,
            imageCdRes = R.string.onboarding_slide_3_image_cd,
            kickerRes = R.string.onboarding_slide_3_kicker,
            titleRes = R.string.onboarding_slide_3_title,
            bodyRes = R.string.onboarding_slide_3_body,
            feats = listOf(
                OnboardingFeat(R.drawable.ic_ob_checkin, R.string.onboarding_slide_3_feat_1),
                OnboardingFeat(R.drawable.ic_ob_pulse, R.string.onboarding_slide_3_feat_2),
                OnboardingFeat(R.drawable.ic_ob_shield, R.string.onboarding_slide_3_feat_3)
            )
        )
    )

    private lateinit var mapHero: OnboardingMapHero
    private lateinit var copy: OnboardingCopy
    private lateinit var dots: OnboardingDots
    private lateinit var footer: OnboardingFooter

    private var currentIndex = 0
    private var swipeDownX = 0f
    private var swipeDownY = 0f
    private var swipeCandidate = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(DarbApplication.wrap(newBase))
    }

    // Swipe detection at the activity level: MapView consumes touches in the
    // hero, so per-view listeners never see them on slides 1–2.
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                swipeDownX = ev.x
                swipeDownY = ev.y
                swipeCandidate = !isDownOnButton(ev.x, ev.y)
            }
            MotionEvent.ACTION_UP -> {
                if (swipeCandidate) {
                    val dx = ev.x - swipeDownX
                    val dy = ev.y - swipeDownY
                    val thresholdPx = 48f * resources.displayMetrics.density
                    if (kotlin.math.abs(dx) >= thresholdPx &&
                        kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.4f
                    ) {
                        val isRtl = ViewCompat.getLayoutDirection(window.decorView) ==
                            ViewCompat.LAYOUT_DIRECTION_RTL
                        val forward = if (isRtl) dx > 0 else dx < 0
                        showPage(currentIndex + if (forward) 1 else -1)
                    }
                }
                swipeCandidate = false
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun isDownOnButton(x: Float, y: Float): Boolean {
        if (!this::footer.isInitialized) return false
        val rect = Rect()
        val buttons = listOf<View>(
            footer.nextButton,
            footer.signinButton
        ) + dots.touches
        return buttons.any { button ->
            button.getGlobalVisibleRect(rect) && rect.contains(x.toInt(), y.toInt())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        enableEdgeToEdge()
        setContentView(R.layout.activity_onboarding)
        val root = findViewById<ConstraintLayout>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(
                left = systemBars.left,
                top = systemBars.top,
                right = systemBars.right,
                bottom = systemBars.bottom
            )
            insets
        }

        mapHero = OnboardingMapHero(
            context = this,
            heroContainer = findViewById(R.id.heroContainer),
            currentSlide = { currentIndex },
            animationsEnabled = { animationsEnabled() },
            isFinishing = { isFinishing }
        )
        copy = OnboardingCopy(findViewById(R.id.textScroll))
        dots = OnboardingDots(
            root = findViewById(R.id.pageDots),
            totalSlides = slides.size,
            animationsEnabled = { animationsEnabled() }
        ) { showPage(it) }
        footer = OnboardingFooter(
            root = findViewById(R.id.footer),
            onNext = {
                if (currentIndex < slides.lastIndex) showPage(currentIndex + 1) else finishOnboarding()
            },
            onSignIn = { finishOnboarding() }
        )
        mapHero.init()

        val restored = savedInstanceState?.getInt(KEY_INDEX, 0) ?: 0
        showPage(restored, animate = savedInstanceState == null)
    }

    override fun onStart() {
        super.onStart()
        if (this::mapHero.isInitialized) mapHero.onStart()
    }

    override fun onResume() {
        super.onResume()
        if (this::mapHero.isInitialized) mapHero.onResume()
    }

    override fun onPause() {
        if (this::mapHero.isInitialized) mapHero.onPause()
        super.onPause()
    }

    override fun onStop() {
        if (this::mapHero.isInitialized) mapHero.onStop()
        super.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        if (this::mapHero.isInitialized) mapHero.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_INDEX, currentIndex)
        if (this::mapHero.isInitialized) mapHero.onSaveInstanceState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        if (this::dots.isInitialized) dots.cancel()
        if (this::mapHero.isInitialized) mapHero.onDestroy()
        super.onDestroy()
    }

    private fun showPage(index: Int, animate: Boolean = true) {
        val target = index.coerceIn(0, slides.lastIndex)
        currentIndex = target
        val isLast = target == slides.lastIndex

        mapHero.bindSlide(slides[target])
        copy.bind(slides[target])
        footer.applySlide(isLast)
        dots.paint(target, animate)

        val useMap = mapHero.applyHeroVisibility()
        mapHero.onSlideChanged(target, useMap)

        val animated = animate && animationsEnabled()
        mapHero.animateHero(animated && !useMap)
        copy.playEntrance(animated)
    }

    private fun finishOnboarding() {
        OnboardingStore(this).setOnboardingCompleted(true)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun animationsEnabled(): Boolean = try {
        Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    } catch (e: Exception) {
        true
    }

    private companion object {
        const val KEY_INDEX = "ob_current_index"
    }
}
