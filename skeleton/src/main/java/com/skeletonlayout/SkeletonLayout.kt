package com.skeletonlayout

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import kotlin.math.PI
import kotlin.math.sin

enum class AnimationStyle { SHIMMER, PULSE }

class SkeletonLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private data class SkeletonViewInfo(val view: SkeletonView, val bounds: RectF)

    private var skeletonVisible = true
    private var animRunnable: Runnable? = null
    private var animStartTime = 0L
    private var cachedViewInfos: List<SkeletonViewInfo>? = null
    private var shimmerProgress = 0f

    private val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shimmerMatrix = Matrix()
    private var shimmerGradient: LinearGradient? = null

    var shimmerColor = Color.parseColor("#F8FAFB")
        set(value) { field = value; rebuildGradient() }
    var shimmerWidth = 0.6f
        set(value) { field = value.coerceIn(0.1f, 1.0f); rebuildGradient() }
    var animationStyle = AnimationStyle.SHIMMER
    var animationDuration = 1500L
        set(value) { field = value; if (skeletonVisible) { stopAnimator(); startAnimator() } }

    init {
        context.theme.obtainStyledAttributes(attrs, R.styleable.SkeletonLayout, 0, 0).apply {
            try {
                skeletonVisible = getBoolean(R.styleable.SkeletonLayout_sl_showOnStart, true)
                shimmerColor = getColor(R.styleable.SkeletonLayout_sl_shimmerColor, Color.parseColor("#F8FAFB"))
                shimmerWidth = getFloat(R.styleable.SkeletonLayout_sl_shimmerWidth, 0.6f)
                animationDuration = getInt(R.styleable.SkeletonLayout_sl_duration, 1500).toLong()
                animationStyle = if (getInt(R.styleable.SkeletonLayout_sl_animationStyle, 0) == 1)
                    AnimationStyle.PULSE else AnimationStyle.SHIMMER
            } finally {
                recycle()
            }
        }
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        require(childCount == 2) {
            "SkeletonLayout must have exactly 2 children: child[0] = content, child[1] = skeleton"
        }
        applyVisibility()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rebuildGradient()
    }

    // Rebuild cached bounds whenever layout changes
    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        cachedViewInfos = null
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (skeletonVisible) startAnimator()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimator()
    }

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        if (!skeletonVisible) return
        when (animationStyle) {
            AnimationStyle.SHIMMER -> drawShimmerOverlay(canvas)
            AnimationStyle.PULSE -> drawPulseOverlay(canvas)
        }
    }

    fun showSkeleton() {
        skeletonVisible = true
        applyVisibility()
        startAnimator()
    }

    fun showContent() {
        skeletonVisible = false
        applyVisibility()
        stopAnimator()
    }

    fun isSkeleton(): Boolean = skeletonVisible
    fun toggle() = if (skeletonVisible) showContent() else showSkeleton()

    fun applyToAllSkeletons(block: SkeletonView.() -> Unit) {
        getViewInfos().forEach { it.view.block() }
    }

    private fun drawShimmerOverlay(canvas: Canvas) {
        val w = width.toFloat()
        if (w == 0f) return
        val translateX = -w * shimmerWidth + shimmerProgress * w * (1f + shimmerWidth)
        shimmerMatrix.setTranslate(translateX, 0f)
        shimmerGradient?.setLocalMatrix(shimmerMatrix)
        shimmerPaint.shader = shimmerGradient
        shimmerPaint.alpha = 255
        for (info in getViewInfos()) {
            canvas.drawRoundRect(info.bounds, info.view.cornerRadius, info.view.cornerRadius, shimmerPaint)
        }
    }

    private fun drawPulseOverlay(canvas: Canvas) {
        val t = (sin(shimmerProgress * PI * 2 - PI / 2).toFloat() + 1f) / 2f
        shimmerPaint.shader = null
        shimmerPaint.color = shimmerColor
        shimmerPaint.alpha = (255 * (0.3f + 0.5f * t)).toInt()
        for (info in getViewInfos()) {
            canvas.drawRoundRect(info.bounds, info.view.cornerRadius, info.view.cornerRadius, shimmerPaint)
        }
        shimmerPaint.alpha = 255
    }

    private fun startAnimator() {
        stopAnimator()
        animStartTime = SystemClock.elapsedRealtime()
        animRunnable = object : Runnable {
            override fun run() {
                val elapsed = (SystemClock.elapsedRealtime() - animStartTime) % animationDuration
                shimmerProgress = elapsed.toFloat() / animationDuration
                this@SkeletonLayout.invalidate()
                this@SkeletonLayout.postDelayed(this, FRAME_INTERVAL_MS)
            }
        }
        post(animRunnable)
    }

    private fun stopAnimator() {
        animRunnable?.let { removeCallbacks(it) }
        animRunnable = null
    }

    private fun rebuildGradient() {
        val w = width.toFloat()
        if (w == 0f) return
        shimmerGradient = LinearGradient(
            0f, 0f, w * shimmerWidth, 0f,
            intArrayOf(Color.TRANSPARENT, shimmerColor, shimmerColor, Color.TRANSPARENT),
            floatArrayOf(0f, 0.35f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        shimmerPaint.shader = shimmerGradient
    }

    private fun getViewInfos(): List<SkeletonViewInfo> {
        return cachedViewInfos ?: buildViewInfos().also { cachedViewInfos = it }
    }

    private fun buildViewInfos(): List<SkeletonViewInfo> {
        val tmpRect = RectF()
        return collectSkeletonViews(getChildAt(1)).map { view ->
            computeBounds(view, tmpRect)
            SkeletonViewInfo(view, RectF(tmpRect))
        }
    }

    private fun computeBounds(view: View, out: RectF) {
        var left = 0f; var top = 0f
        var current: View = view
        while (current !== this) {
            left += current.left
            top += current.top
            current = current.parent as? View ?: break
        }
        out.set(left, top, left + view.width, top + view.height)
    }

    private fun applyVisibility() {
        getChildAt(0)?.visibility = if (skeletonVisible) View.INVISIBLE else View.VISIBLE
        getChildAt(1)?.visibility = if (skeletonVisible) View.VISIBLE else View.GONE
        cachedViewInfos = null
    }

    private fun collectSkeletonViews(view: View?): List<SkeletonView> {
        if (view == null) return emptyList()
        if (view is SkeletonView) return listOf(view)
        if (view is ViewGroup) {
            return (0 until view.childCount).flatMap { collectSkeletonViews(view.getChildAt(it)) }
        }
        return emptyList()
    }

    companion object {
        private const val FRAME_INTERVAL_MS = 33L // 30fps
    }
}
