package com.skeletonlayout

import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.util.AttributeSet
import android.view.View
import android.view.ViewOutlineProvider

class SkeletonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var cornerRadius = 8f.dp
        set(value) { field = value; invalidateOutline() }

    var baseColor = Color.parseColor("#E2E8EE")
        set(value) { field = value; setBackgroundColor(value) }

    init {
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, cornerRadius)
            }
        }
        clipToOutline = true
        setBackgroundColor(baseColor)

        context.theme.obtainStyledAttributes(attrs, R.styleable.SkeletonView, 0, 0).apply {
            try {
                cornerRadius = getDimension(R.styleable.SkeletonView_sv_cornerRadius, 8f.dp)
                baseColor = getColor(R.styleable.SkeletonView_sv_baseColor, Color.parseColor("#E2E8EE"))
            } finally {
                recycle()
            }
        }
    }

    private val Float.dp get() = this * context.resources.displayMetrics.density
}
