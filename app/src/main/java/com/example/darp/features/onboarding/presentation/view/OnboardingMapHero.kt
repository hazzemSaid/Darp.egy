package com.example.darp.features.onboarding.presentation.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.example.darp.BuildConfig
import com.example.darp.R
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

/**
 * Onboarding hero (onboarding_hero.xml): the live MapTiler map on slides 1–2
 * over the fallback illustration. Slide 1 draws a single route; slide 2
 * draws two legs through a rest spot (spot 1 -> spot 2 -> spot 3), each leg
 * and spot styled differently. Falls back to the illustration whenever the
 * map is unavailable (no key in .env, offline, or the style never loads).
 */
internal class OnboardingMapHero(
    private val context: Context,
    heroContainer: View,
    private val currentSlide: () -> Int,
    private val animationsEnabled: () -> Boolean,
    private val isFinishing: () -> Boolean
) {

    private val mapView: MapView = heroContainer.findViewById(R.id.mapView)
    private val heroImage: ImageView = heroContainer.findViewById(R.id.illustrationImage)
    private val routeView: OnboardingRouteView = heroContainer.findViewById(R.id.routeView)
    private val logoView: OnboardingLogoView = heroContainer.findViewById(R.id.logoView)
    private val logoBackdrop: View = heroContainer.findViewById(R.id.logoBackdrop)

    private var mapLibreMap: MapLibreMap? = null
    private var mapStyle: Style? = null
    private var routeSource: GeoJsonSource? = null
    private var leg1Source: GeoJsonSource? = null
    private var leg2Source: GeoJsonSource? = null
    private var haloSource: GeoJsonSource? = null
    private var haloLayer: CircleLayer? = null
    private var movingSource: GeoJsonSource? = null
    private var routeAnimator: ValueAnimator? = null
    private var haloAnimator: ValueAnimator? = null
    private var routeGeneration = 0

    // Init state machine: idle -> loading (style requested) -> ready.
    // Failures are retryable (offline / stalled style), never permanent —
    // a missing API key is the only non-retryable case.
    private var mapReady = false
    private var initInProgress = false
    private var styleAttempts = 0
    private var configMissing = false
    private var destroyed = false
    private var resumed = false
    private var mapShownOnce = false
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private val mapHandler = Handler(Looper.getMainLooper())
    private val styleTimeout = Runnable { onStyleTimeout() }
    private val routeRestart = Runnable {
        if (!destroyed && !isFinishing() && (currentSlide() == 0 || currentSlide() == 1)) {
            startCurrentRouteAnimation()
        }
    }
    private val restRunnable = Runnable {
        if (!destroyed && currentSlide() == 1 && !isFinishing()) startLeg2Animation()
    }

    // ---------- Activity lifecycle forwarding ----------

    fun onStart() = mapView.onStart()

    fun onResume() {
        mapView.onResume()
        resumed = true
        // Animations only start once the screen is actually resumed; if the
        // style finished loading while paused, kick the route off now.
        if (!destroyed && mapReady && applyHeroVisibility()) startCurrentRouteAnimation()
    }

    fun onPause() {
        resumed = false
        mapView.onPause()
    }

    fun onStop() = mapView.onStop()

    fun onLowMemory() = mapView.onLowMemory()

    fun onSaveInstanceState(outState: Bundle) = mapView.onSaveInstanceState(outState)

    fun onDestroy() {
        destroyed = true
        resumed = false
        stopRouteAnimation()
        logoView.stopAnimation()
        mapHandler.removeCallbacks(routeRestart)
        mapHandler.removeCallbacks(styleTimeout)
        unregisterNetworkCallback()
        mapView.onDestroy()
    }

    // ---------- Slide binding ----------

    fun bindSlide(slide: OnboardingSlide) {
        heroImage.setImageResource(slide.imageRes)
        heroImage.contentDescription = context.getString(slide.imageCdRes)
    }

    /** Returns true when the live map is the visible hero for the current slide. */
    fun applyHeroVisibility(): Boolean {
        val slide = currentSlide()
        val useMap = (slide == 0 || slide == 1) && mapReady
        val showLogo = slide == 2
        // The MapView stays VISIBLE underneath the illustration (a GONE
        // MapView never initializes its GL surface / loads the style);
        // the illustration simply covers it when the map is not in use.
        // Slide 3 skips both map and illustration: the animated logo is
        // the hero there.
        heroImage.visibility = if (useMap || showLogo) View.GONE else View.VISIBLE
        logoBackdrop.visibility = if (showLogo) View.VISIBLE else View.GONE
        logoView.visibility = if (showLogo) View.VISIBLE else View.GONE
        routeView.visibility = if (!useMap && slide == 0) View.VISIBLE else View.GONE
        if (mapReady) {
            applyMapMode()
        } else if ((slide == 0 || slide == 1) && !configMissing) {
            init() // idempotent retry when a map slide is shown
        }
        if (useMap && !mapShownOnce) {
            // First reveal: fade the finished map in over the illustration
            // instead of an abrupt swap.
            mapShownOnce = true
            mapView.alpha = 0f
            mapView.animate().alpha(1f).setDuration(450).start()
        } else if (useMap) {
            mapView.alpha = 1f
        }
        return useMap
    }

    fun onSlideChanged(target: Int, useMap: Boolean) {
        if (target == 0 && !useMap) routeView.startAnimation() else routeView.reset()
        if (target == 2) logoView.startAnimation() else logoView.stopAnimation()
        if (useMap) startCurrentRouteAnimation() else stopRouteAnimation()
    }

    fun animateHero(animated: Boolean) {
        heroImage.animate().cancel()
        if (!animated) {
            heroImage.alpha = 1f
            heroImage.scaleX = 1f
            heroImage.scaleY = 1f
            return
        }
        heroImage.alpha = 0.3f
        heroImage.scaleX = 1.07f
        heroImage.scaleY = 1.07f
        heroImage.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(1100)
            .setInterpolator(PathInterpolator(0.16f, 1f, 0.3f, 1f))
            .start()
    }

    // ---------- Map init ----------

    /**
     * Starts (or retries) map loading. Idempotent: safe to call from
     * onCreate, from [applyHeroVisibility] when a map slide is shown, and
     * from the network callback when connectivity returns.
     */
    fun init() {
        if (destroyed || mapReady || initInProgress) return
        // Key comes from .env (project root) via BuildConfig — never hardcode it.
        // A missing key is a build-config error, so it is not retried.
        if (BuildConfig.MAPTILER_API_KEY.isBlank()) {
            configMissing = true
            return
        }
        if (!isOnline()) {
            registerNetworkCallback()
            return
        }
        initInProgress = true
        styleAttempts = 0
        registerNetworkCallback()
        val existing = mapLibreMap
        if (existing != null) {
            loadStyle(existing)
            return
        }
        mapView.getMapAsync { map ->
            if (destroyed) return@getMapAsync
            mapLibreMap = map
            map.uiSettings.apply {
                isLogoEnabled = false
                isCompassEnabled = false
                isRotateGesturesEnabled = false
                isTiltGesturesEnabled = false
                isScrollGesturesEnabled = false
                isDoubleTapGesturesEnabled = false
                isQuickZoomGesturesEnabled = false
            }
            map.moveCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(CAM_START)
                        .zoom(13.3)
                        .bearing(-60.0)
                        .build()
                )
            )
            loadStyle(map)
        }
    }

    private fun loadStyle(map: MapLibreMap) {
        map.setStyle(Style.Builder().fromUri(maptilerStyleUrl)) style@{ style ->
            if (destroyed) return@style
            mapHandler.removeCallbacks(styleTimeout)
            setupRouteLayers(style)
            mapReady = true
            initInProgress = false
            styleAttempts = 0
            unregisterNetworkCallback()
            if (applyHeroVisibility()) startCurrentRouteAnimation()
        }
        mapHandler.removeCallbacks(styleTimeout)
        mapHandler.postDelayed(styleTimeout, STYLE_TIMEOUT_MS)
    }

    /** Style stalled: retry once, then leave the hero retryable for the next trigger. */
    private fun onStyleTimeout() {
        if (destroyed || mapReady) return
        val map = mapLibreMap
        if (map != null && styleAttempts < 1) {
            styleAttempts++
            loadStyle(map)
        } else {
            initInProgress = false
        }
    }

    private fun registerNetworkCallback() {
        if (networkCallback != null || destroyed) return
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                mapHandler.post { if (!destroyed && !mapReady) init() }
            }
        }
        try {
            cm.registerDefaultNetworkCallback(callback)
            networkCallback = callback
        } catch (e: Exception) {
            // Registration is best-effort; slide-show retries still cover us.
        }
    }

    private fun unregisterNetworkCallback() {
        val callback = networkCallback ?: return
        networkCallback = null
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.unregisterNetworkCallback(callback)
        } catch (e: Exception) {
            // Already unregistered — nothing to do.
        }
    }

    private fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun startCurrentRouteAnimation() {
        if (destroyed || !resumed || isFinishing()) return
        when (currentSlide()) {
            0 -> startRouteAnimation()
            1 -> startMultiStopAnimation()
        }
    }

    /** Slide 1 shows the single route; slide 2 shows the two legs + spots. */
    private fun applyMapMode() {
        val multi = currentSlide() == 1
        setMapLayerVisibility(LAYER_ROUTE, !multi)
        setMapLayerVisibility(LAYER_ROUTE_CASING, !multi)
        setMapLayerVisibility(LAYER_START, !multi)
        setMapLayerVisibility(LAYER_END, !multi)
        setMapLayerVisibility(LAYER_LEG1, multi)
        setMapLayerVisibility(LAYER_LEG1_CASING, multi)
        setMapLayerVisibility(LAYER_LEG2, multi)
        setMapLayerVisibility(LAYER_LEG2_CASING, multi)
        setMapLayerVisibility(LAYER_SPOT1, multi)
        setMapLayerVisibility(LAYER_SPOT2, multi)
        setMapLayerVisibility(LAYER_SPOT3, multi)
        setMapLayerVisibility(LAYER_SPOT2_HALO, multi)
    }

    private fun setMapLayerVisibility(layerId: String, visible: Boolean) {
        mapStyle?.getLayer(layerId)?.setProperties(
            PropertyFactory.visibility(if (visible) Property.VISIBLE else Property.NONE)
        )
    }

    private fun setupRouteLayers(style: Style) {
        mapStyle = style
        val lime = ContextCompat.getColor(context, R.color.darb_lime)
        val ink = ContextCompat.getColor(context, R.color.darb_ink)
        val rest = ContextCompat.getColor(context, R.color.darb_rest_solid)
        val start = ROUTE_POINTS.first()
        val end = ROUTE_POINTS.last()
        val spot2 = ROUTE_POINTS[SPOT2_INDEX]

        val route = GeoJsonSource(SOURCE_ROUTE, LineString.fromLngLats(emptyList()))
        style.addSource(route)
        routeSource = route
        style.addLayer(
            LineLayer(LAYER_ROUTE_CASING, SOURCE_ROUTE).apply {
                setProperties(
                    PropertyFactory.lineColor(ink),
                    PropertyFactory.lineWidth(9f),
                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                    PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                )
            }
        )
        style.addLayer(
            LineLayer(LAYER_ROUTE, SOURCE_ROUTE).apply {
                setProperties(
                    PropertyFactory.lineColor(lime),
                    PropertyFactory.lineWidth(5f),
                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                    PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                )
            }
        )

        val startSource = GeoJsonSource(SOURCE_START, Point.fromLngLat(start.longitude, start.latitude))
        style.addSource(startSource)
        style.addLayer(
            CircleLayer(LAYER_START, SOURCE_START).apply {
                setProperties(
                    PropertyFactory.circleColor(lime),
                    PropertyFactory.circleRadius(6f),
                    PropertyFactory.circleStrokeColor(ink),
                    PropertyFactory.circleStrokeWidth(2f)
                )
            }
        )
        val endSource = GeoJsonSource(SOURCE_END, Point.fromLngLat(end.longitude, end.latitude))
        style.addSource(endSource)
        style.addLayer(
            CircleLayer(LAYER_END, SOURCE_END).apply {
                setProperties(
                    PropertyFactory.circleColor(lime),
                    PropertyFactory.circleRadius(7f),
                    PropertyFactory.circleStrokeColor(ink),
                    PropertyFactory.circleStrokeWidth(2.5f)
                )
            }
        )

        // --- Slide 2: multi-spot route (different drawing per leg/spot) ---
        // Leg 1 (spot 1 -> rest spot 2): solid lime, same casing style.
        val leg1 = GeoJsonSource(SOURCE_LEG1, LineString.fromLngLats(emptyList()))
        style.addSource(leg1)
        leg1Source = leg1
        style.addLayer(
            LineLayer(LAYER_LEG1_CASING, SOURCE_LEG1).apply {
                setProperties(
                    PropertyFactory.lineColor(ink),
                    PropertyFactory.lineWidth(9f),
                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                    PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                )
            }
        )
        style.addLayer(
            LineLayer(LAYER_LEG1, SOURCE_LEG1).apply {
                setProperties(
                    PropertyFactory.lineColor(lime),
                    PropertyFactory.lineWidth(5f),
                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                    PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                )
            }
        )

        // Leg 2 (rest spot 2 -> spot 3): dashed amber — visually distinct.
        val leg2 = GeoJsonSource(SOURCE_LEG2, LineString.fromLngLats(emptyList()))
        style.addSource(leg2)
        leg2Source = leg2
        style.addLayer(
            LineLayer(LAYER_LEG2_CASING, SOURCE_LEG2).apply {
                setProperties(
                    PropertyFactory.lineColor(ink),
                    PropertyFactory.lineWidth(9f),
                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                    PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                )
            }
        )
        style.addLayer(
            LineLayer(LAYER_LEG2, SOURCE_LEG2).apply {
                setProperties(
                    PropertyFactory.lineColor(rest),
                    PropertyFactory.lineWidth(5f),
                    PropertyFactory.lineDasharray(arrayOf(2.2f, 1.6f)),
                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                    PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                )
            }
        )

        // Rest halo at spot 2: stroked circle only, radius/opacity animated
        // while the runner rests there (and once on arrival at spot 3).
        val halo = GeoJsonSource(SOURCE_SPOT2_HALO, Point.fromLngLat(spot2.longitude, spot2.latitude))
        style.addSource(halo)
        haloSource = halo
        val haloLayerInstance = CircleLayer(LAYER_SPOT2_HALO, SOURCE_SPOT2_HALO).apply {
            setProperties(
                PropertyFactory.circleColor(0),
                PropertyFactory.circleRadius(16f),
                PropertyFactory.circleStrokeColor(rest),
                PropertyFactory.circleStrokeWidth(3f),
                PropertyFactory.circleStrokeOpacity(0.9f)
            )
        }
        style.addLayer(haloLayerInstance)
        haloLayer = haloLayerInstance

        // Spot pins as generated bitmap icons, each drawn differently:
        // camera (group photo at the start), coffee cup (drink/rest midway),
        // sparkle (good vibes at the finish).
        style.addImage(IMAGE_SPOT1, spotIconBitmap(SPOT_ICON_PHOTO, lime, ink, ink))
        style.addImage(IMAGE_SPOT2, spotIconBitmap(SPOT_ICON_DRINK, rest, ink, 0xFFFFFFFF.toInt()))
        style.addImage(IMAGE_SPOT3, spotIconBitmap(SPOT_ICON_VIBES, ink, ink, lime))
        addSpotLayer(style, LAYER_SPOT1, SOURCE_SPOT1, start, IMAGE_SPOT1)
        addSpotLayer(style, LAYER_SPOT2, SOURCE_SPOT2, spot2, IMAGE_SPOT2)
        addSpotLayer(style, LAYER_SPOT3, SOURCE_SPOT3, end, IMAGE_SPOT3)

        val moving = GeoJsonSource(SOURCE_MOVING, Point.fromLngLat(start.longitude, start.latitude))
        style.addSource(moving)
        movingSource = moving
        style.addLayer(
            CircleLayer(LAYER_MOVING, SOURCE_MOVING).apply {
                setProperties(
                    PropertyFactory.circleColor(lime),
                    PropertyFactory.circleRadius(9f),
                    PropertyFactory.circleStrokeColor(ink),
                    PropertyFactory.circleStrokeWidth(3f)
                )
            }
        )
    }

    private fun addSpotLayer(style: Style, layerId: String, sourceId: String, point: LatLng, image: String) {
        val source = GeoJsonSource(sourceId, Point.fromLngLat(point.longitude, point.latitude))
        style.addSource(source)
        style.addLayer(
            SymbolLayer(layerId, sourceId).apply {
                setProperties(
                    PropertyFactory.iconImage(image),
                    PropertyFactory.iconSize(0.62f),
                    PropertyFactory.iconAllowOverlap(true),
                    PropertyFactory.iconIgnorePlacement(true)
                )
            }
        )
    }

    /** Spot pin disc with a hand-drawn glyph (camera / drink / sparkle). */
    private fun spotIconBitmap(
        kind: Int,
        fillColor: Int,
        strokeColor: Int,
        glyphColor: Int
    ): Bitmap {
        val size = 144
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = size / 2f
        val radius = 60f
        canvas.drawCircle(
            center, center, radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fillColor
                style = Paint.Style.FILL
            }
        )
        canvas.drawCircle(
            center, center, radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = strokeColor
                style = Paint.Style.STROKE
                strokeWidth = 8f
            }
        )
        val glyphStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = glyphColor
            style = Paint.Style.STROKE
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val glyphFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = glyphColor
            style = Paint.Style.FILL
        }
        when (kind) {
            SPOT_ICON_PHOTO -> {
                // Camera: rounded body, lens ring, flash dot.
                val body = android.graphics.RectF(center - 30f, center - 19f, center + 30f, center + 24f)
                canvas.drawRoundRect(body, 9f, 9f, glyphStroke)
                canvas.drawCircle(center, center + 2f, 13f, glyphStroke)
                canvas.drawCircle(center, center + 2f, 4.5f, glyphFill)
                canvas.drawCircle(center + 21f, center - 10f, 3.5f, glyphFill)
                canvas.drawLine(center - 11f, center - 19f, center - 11f, center - 26f, glyphStroke)
                canvas.drawLine(center + 3f, center - 26f, center + 3f, center - 19f, glyphStroke)
                canvas.drawLine(center - 11f, center - 26f, center + 3f, center - 26f, glyphStroke)
            }
            SPOT_ICON_DRINK -> {
                // Coffee cup: tapered cup, lid, straw, sleeve band.
                val cup = android.graphics.Path().apply {
                    moveTo(center - 22f, center - 13f)
                    lineTo(center + 22f, center - 13f)
                    lineTo(center + 16f, center + 27f)
                    lineTo(center - 16f, center + 27f)
                    close()
                }
                canvas.drawPath(cup, glyphStroke)
                canvas.drawLine(center - 26f, center - 20f, center + 26f, center - 20f, glyphStroke)
                canvas.drawLine(center + 5f, center - 20f, center + 15f, center - 33f, glyphStroke)
                canvas.drawLine(center - 19f, center + 5f, center + 19f, center + 5f, glyphStroke)
            }
            else -> {
                // Vibes: four-point sparkle with a small companion dot.
                val sparkle = android.graphics.Path().apply {
                    moveTo(center, center - 31f)
                    quadTo(center + 6f, center - 6f, center + 31f, center)
                    quadTo(center + 6f, center + 6f, center, center + 31f)
                    quadTo(center - 6f, center + 6f, center - 31f, center)
                    quadTo(center - 6f, center - 6f, center, center - 31f)
                    close()
                }
                canvas.drawPath(sparkle, glyphFill)
                canvas.drawCircle(center + 25f, center - 25f, 3.5f, glyphFill)
            }
        }
        return bitmap
    }

    // ---------- Slide 1: single route ----------

    private fun startRouteAnimation() {
        if (!mapReady || isFinishing()) return
        stopRouteAnimation()
        if (!animationsEnabled()) {
            updateRoute(1f)
            return
        }
        routeAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 6000
            interpolator = PathInterpolator(0.55f, 0f, 0.25f, 1f)
            addUpdateListener { updateRoute(it.animatedValue as Float) }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (currentSlide() == 0 && !isFinishing()) {
                        mapHandler.postDelayed(routeRestart, 900)
                    }
                }
            })
            start()
        }
    }

    private fun updateRoute(fraction: Float) {
        val route = routeSource ?: return
        val moving = movingSource ?: return
        val map = mapLibreMap ?: return
        val f = fraction.coerceIn(0f, 1f)

        val result = pointAtFraction(ROUTE_POINTS, f)
        val current = result.second
        route.setGeoJson(LineString.fromLngLats(result.first))
        moving.setGeoJson(Point.fromLngLat(current.longitude, current.latitude))

        val camLat = CAM_START.latitude + (CAM_END.latitude - CAM_START.latitude) * f
        val camLng = CAM_START.longitude + (CAM_END.longitude - CAM_START.longitude) * f
        map.moveCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder()
                    .target(LatLng(camLat, camLng))
                    .zoom(13.3 + 0.3 * f)
                    .bearing(-60.0)
                    .build()
            )
        )
    }

    // ---------- Slide 2: multi-spot route with a rest stop ----------

    private val leg1Points: List<LatLng> get() = ROUTE_POINTS.subList(0, SPOT2_INDEX + 1)
    private val leg2Points: List<LatLng> get() = ROUTE_POINTS.subList(SPOT2_INDEX, ROUTE_POINTS.size)
    private val spot2Point: LatLng get() = ROUTE_POINTS[SPOT2_INDEX]

    private fun startMultiStopAnimation() {
        if (!mapReady || isFinishing()) return
        stopRouteAnimation()
        val leg1 = leg1Source ?: return
        val leg2 = leg2Source ?: return
        val moving = movingSource ?: return
        leg1.setGeoJson(LineString.fromLngLats(emptyList()))
        leg2.setGeoJson(LineString.fromLngLats(emptyList()))
        moving.setGeoJson(Point.fromLngLat(leg1Points.first().longitude, leg1Points.first().latitude))
        moveCameraFollowing(leg1Points.first(), 13.2f)
        if (!animationsEnabled()) {
            leg1.setGeoJson(LineString.fromLngLats(leg1Points.map { Point.fromLngLat(it.longitude, it.latitude) }))
            leg2.setGeoJson(LineString.fromLngLats(leg2Points.map { Point.fromLngLat(it.longitude, it.latitude) }))
            moving.setGeoJson(Point.fromLngLat(leg2Points.last().longitude, leg2Points.last().latitude))
            moveCameraFollowing(leg2Points.last(), 13.3f)
            return
        }
        startLegAnimation(leg1Points, leg1, durationMs = 3600, zoomFrom = 13.2f, zoomTo = 13.5f) {
            // Arrived at spot 2: rest — halo pulses, then leg 2 begins.
            pulseHalo(spot2Point)
            mapHandler.postDelayed(restRunnable, 1750)
        }
    }

    private fun startLeg2Animation() {
        if (destroyed || !resumed) return
        val leg2 = leg2Source ?: return
        moveCameraFollowing(spot2Point, 13.6f)
        startLegAnimation(leg2Points, leg2, durationMs = 4600, zoomFrom = 13.5f, zoomTo = 13.3f) {
            // Arrived at spot 3: one arrival pulse, then the loop restarts.
            pulseHalo(leg2Points.last())
            mapHandler.postDelayed(routeRestart, 1400)
        }
    }

    private fun startLegAnimation(
        points: List<LatLng>,
        source: GeoJsonSource,
        durationMs: Long,
        zoomFrom: Float,
        zoomTo: Float,
        onEnd: () -> Unit
    ) {
        val generation = routeGeneration
        val moving = movingSource ?: return
        routeAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = durationMs
            interpolator = PathInterpolator(0.45f, 0f, 0.25f, 1f)
            addUpdateListener {
                val f = it.animatedValue as Float
                val result = pointAtFraction(points, f)
                source.setGeoJson(LineString.fromLngLats(result.first))
                val current = result.second
                moving.setGeoJson(Point.fromLngLat(current.longitude, current.latitude))
                moveCameraFollowing(current, zoomFrom + (zoomTo - zoomFrom) * f)
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (generation == routeGeneration && currentSlide() == 1 && !isFinishing()) onEnd()
                }
            })
            start()
        }
    }

    /** Expanding ring at [point] — the "resting here" cue at spot 2. */
    private fun pulseHalo(point: LatLng) {
        val halo = haloSource ?: return
        val layer = haloLayer ?: return
        halo.setGeoJson(Point.fromLngLat(point.longitude, point.latitude))
        haloAnimator?.cancel()
        haloAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 850
            repeatCount = 1
            addUpdateListener {
                val f = it.animatedValue as Float
                layer.setProperties(
                    PropertyFactory.circleRadius(14f + 28f * f),
                    PropertyFactory.circleStrokeOpacity(0.9f * (1f - f))
                )
            }
            start()
        }
    }

    private fun moveCameraFollowing(target: LatLng, zoom: Float) {
        mapLibreMap?.moveCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder()
                    .target(target)
                    .zoom(zoom.toDouble())
                    .bearing(-60.0)
                    .build()
            )
        )
    }

    private fun stopRouteAnimation() {
        routeGeneration++
        routeAnimator?.cancel()
        routeAnimator = null
        haloAnimator?.cancel()
        haloAnimator = null
        mapHandler.removeCallbacks(routeRestart)
        mapHandler.removeCallbacks(restRunnable)
    }

    /**
     * Partial polyline up to [fraction] of the route length, plus the exact
     * interpolated point at that fraction — so the line and the moving dot
     * always sit on the road geometry.
     */
    private fun pointAtFraction(
        points: List<LatLng>,
        fraction: Float
    ): Pair<List<Point>, LatLng> {
        val f = fraction.coerceIn(0f, 1f)
        val cumulative = ArrayList<Double>(points.size)
        var total = 0.0
        cumulative.add(0.0)
        for (i in 1 until points.size) {
            val a = points[i - 1]
            val b = points[i]
            val dLat = b.latitude - a.latitude
            val dLng = b.longitude - a.longitude
            total += kotlin.math.sqrt(dLat * dLat + dLng * dLng)
            cumulative.add(total)
        }
        val target = total * f
        val partial = ArrayList<Point>()
        partial.add(Point.fromLngLat(points[0].longitude, points[0].latitude))
        var current = points[0]
        for (i in 1 until points.size) {
            val segEnd = cumulative[i]
            val a = points[i - 1]
            val b = points[i]
            if (target >= segEnd) {
                partial.add(Point.fromLngLat(b.longitude, b.latitude))
                current = b
            } else {
                val segStart = cumulative[i - 1]
                val segLength = (segEnd - segStart).takeIf { it > 0 } ?: 1.0
                val t = ((target - segStart) / segLength).toFloat()
                current = LatLng(
                    a.latitude + (b.latitude - a.latitude) * t,
                    a.longitude + (b.longitude - a.longitude) * t
                )
                partial.add(Point.fromLngLat(current.longitude, current.latitude))
                break
            }
        }
        return Pair(partial, current)
    }

    private companion object {
        // MapTiler key is read from .env at build time (BuildConfig.MAPTILER_API_KEY);
        // restrict it by referrer/app in the MapTiler console in production.
        private val maptilerStyleUrl: String
            get() = "https://api.maptiler.com/maps/streets-v2/style.json?key=${BuildConfig.MAPTILER_API_KEY}"

        const val SOURCE_ROUTE = "darb-route-source"
        const val SOURCE_START = "darb-route-start-source"
        const val SOURCE_END = "darb-route-end-source"
        const val SOURCE_MOVING = "darb-route-moving-source"
        const val LAYER_ROUTE = "darb-route-layer"
        const val LAYER_ROUTE_CASING = "darb-route-casing-layer"
        const val LAYER_START = "darb-route-start-layer"
        const val LAYER_END = "darb-route-end-layer"
        const val LAYER_MOVING = "darb-route-moving-layer"

        // Slide 2 multi-spot layers.
        const val SOURCE_LEG1 = "darb-leg1-source"
        const val SOURCE_LEG2 = "darb-leg2-source"
        const val SOURCE_SPOT1 = "darb-spot1-source"
        const val SOURCE_SPOT2 = "darb-spot2-source"
        const val SOURCE_SPOT3 = "darb-spot3-source"
        const val SOURCE_SPOT2_HALO = "darb-spot2-halo-source"
        const val LAYER_LEG1 = "darb-leg1-layer"
        const val LAYER_LEG1_CASING = "darb-leg1-casing-layer"
        const val LAYER_LEG2 = "darb-leg2-layer"
        const val LAYER_LEG2_CASING = "darb-leg2-casing-layer"
        const val LAYER_SPOT1 = "darb-spot1-layer"
        const val LAYER_SPOT2 = "darb-spot2-layer"
        const val LAYER_SPOT3 = "darb-spot3-layer"
        const val LAYER_SPOT2_HALO = "darb-spot2-halo-layer"
        const val IMAGE_SPOT1 = "darb-spot1-icon"
        const val IMAGE_SPOT2 = "darb-spot2-icon"
        const val IMAGE_SPOT3 = "darb-spot3-icon"

        // Drink/rest spot on slide 2: index into ROUTE_POINTS (~Sporting/Ibrahimia
        // on the Corniche, among the cafes). Leg 1 = start..this point, leg 2 = this..end.
        const val SPOT2_INDEX = 36

        // Spot glyph kinds (see spotIconBitmap).
        const val SPOT_ICON_PHOTO = 0
        const val SPOT_ICON_DRINK = 1
        const val SPOT_ICON_VIBES = 2

        // How long to wait for the MapTiler style before one silent retry.
        const val STYLE_TIMEOUT_MS = 12000L

        // Alexandria Corniche: Montaza -> Bibliotheca Alexandrina (Chatby).
        // Geometry snapped to the road network (foot routing), simplified to ~120m steps,
        // so the moving dot travels along the Corniche road itself.
        val ROUTE_POINTS = listOf(
            LatLng(31.270105, 29.988290),
            LatLng(31.269457, 29.987207),
            LatLng(31.268450, 29.986754),
            LatLng(31.267340, 29.987205),
            LatLng(31.266208, 29.987317),
            LatLng(31.264640, 29.986638),
            LatLng(31.263608, 29.985876),
            LatLng(31.262693, 29.984776),
            LatLng(31.262125, 29.983652),
            LatLng(31.261777, 29.982449),
            LatLng(31.260956, 29.981627),
            LatLng(31.259899, 29.981116),
            LatLng(31.258586, 29.980049),
            LatLng(31.257819, 29.979070),
            LatLng(31.256890, 29.978214),
            LatLng(31.255981, 29.977449),
            LatLng(31.255280, 29.976436),
            LatLng(31.254731, 29.975341),
            LatLng(31.254575, 29.974062),
            LatLng(31.253813, 29.973027),
            LatLng(31.252835, 29.972303),
            LatLng(31.251427, 29.970633),
            LatLng(31.250570, 29.969728),
            LatLng(31.249545, 29.969013),
            LatLng(31.248629, 29.968061),
            LatLng(31.247826, 29.966997),
            LatLng(31.246386, 29.965789),
            LatLng(31.245325, 29.965085),
            LatLng(31.244503, 29.964170),
            LatLng(31.243755, 29.963219),
            LatLng(31.242920, 29.962315),
            LatLng(31.242360, 29.961150),
            LatLng(31.241530, 29.960127),
            LatLng(31.240806, 29.959149),
            LatLng(31.241037, 29.957815),
            LatLng(31.240835, 29.956571),
            LatLng(31.239961, 29.955332),
            LatLng(31.239272, 29.954281),
            LatLng(31.238214, 29.953607),
            LatLng(31.237332, 29.952879),
            LatLng(31.236838, 29.951752),
            LatLng(31.236507, 29.950477),
            LatLng(31.234134, 29.947430),
            LatLng(31.233352, 29.946538),
            LatLng(31.232433, 29.945735),
            LatLng(31.231464, 29.944626),
            LatLng(31.230519, 29.943718),
            LatLng(31.229647, 29.942831),
            LatLng(31.228197, 29.941414),
            LatLng(31.229278, 29.941189),
            LatLng(31.228143, 29.941017),
            LatLng(31.227840, 29.939800),
            LatLng(31.227391, 29.938652),
            LatLng(31.226733, 29.937605),
            LatLng(31.225972, 29.936631),
            LatLng(31.225133, 29.935776),
            LatLng(31.223832, 29.934183),
            LatLng(31.223027, 29.933185),
            LatLng(31.221288, 29.930984),
            LatLng(31.220478, 29.929874),
            LatLng(31.219824, 29.928755),
            LatLng(31.219166, 29.927553),
            LatLng(31.218333, 29.926402),
            LatLng(31.217616, 29.925366),
            LatLng(31.216945, 29.924341),
            LatLng(31.216233, 29.923048),
            LatLng(31.215519, 29.922098),
            LatLng(31.214808, 29.920675),
            LatLng(31.214217, 29.919274),
            LatLng(31.213509, 29.918258),
            LatLng(31.212731, 29.917364),
            LatLng(31.212035, 29.916378),
            LatLng(31.211639, 29.915129),
            LatLng(31.211292, 29.913888),
            LatLng(31.210812, 29.912732),
            LatLng(31.210272, 29.911566),
            LatLng(31.210074, 29.910292),
            LatLng(31.209057, 29.910218),
        )
        val CAM_START = LatLng(31.261264, 29.981935)
        val CAM_END = LatLng(31.214982, 29.921023)
    }
}
