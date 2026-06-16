package com.example.skeletonapp

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.skeletonapp.databinding.ActivityMainBinding
import com.skeletonlayout.AnimationStyle

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private val baseColorOptions = listOf(
        "#E8ECF0", "#E2E8EE", "#CDD5DF", "#A8B5C5", "#D6E4F0"
    )
    private val shimmerColorOptions = listOf(
        "#FFFFFF", "#F8FAFB", "#FFF9F0", "#F0F4FF", "#FFFDE7"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupColorRows()
        setupSliders()
        setupButtons()
        updateToggleText()
    }

    private fun setupColorRows() {
        baseColorOptions.forEachIndexed { index, hex ->
            val circle = createColorCircle(Color.parseColor(hex)) {
                binding.skeletonCard.applyToAllSkeletons { baseColor = Color.parseColor(hex) }
                updateSelection(binding.rowBaseColors, index)
            }
            binding.rowBaseColors.addView(circle)
            if (index == 1) setSelected(circle, true)
        }

        shimmerColorOptions.forEachIndexed { index, hex ->
            val circle = createColorCircle(Color.parseColor(hex)) {
                binding.skeletonCard.shimmerColor = Color.parseColor(hex)
                updateSelection(binding.rowShimmerColors, index)
            }
            binding.rowShimmerColors.addView(circle)
            if (index == 1) setSelected(circle, true)
        }
    }

    private fun setupSliders() {
        binding.sliderCornerRadius.addOnChangeListener { _, value, _ ->
            val radiusPx = value * resources.displayMetrics.density
            binding.skeletonCard.applyToAllSkeletons { cornerRadius = radiusPx }
        }
        binding.sliderSpeed.addOnChangeListener { _, value, _ ->
            binding.skeletonCard.animationDuration = value.toLong()
        }
        binding.sliderShimmerWidth.addOnChangeListener { _, value, _ ->
            binding.skeletonCard.shimmerWidth = value
        }
        binding.toggleAnimStyle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            binding.skeletonCard.animationStyle =
                if (checkedId == R.id.btnStyleShimmer) AnimationStyle.SHIMMER else AnimationStyle.PULSE
        }
    }

    private fun setupButtons() {
        binding.btnToggle.setOnClickListener {
            binding.skeletonCard.toggle()
            updateToggleText()
        }
        binding.btnReload.setOnClickListener {
            binding.skeletonCard.showSkeleton()
            updateToggleText()
            startCountdown(5)
        }
    }

    private fun startCountdown(seconds: Int) {
        handler.removeCallbacksAndMessages(null)
        binding.btnReload.isEnabled = false
        var remaining = seconds

        fun tick() {
            binding.btnReload.text = "Simulating... ${remaining}s"
            if (remaining <= 0) {
                binding.skeletonCard.showContent()
                binding.btnReload.text = "Simulate Load"
                binding.btnReload.isEnabled = true
                updateToggleText()
                return
            }
            remaining--
            handler.postDelayed(::tick, 1000)
        }
        ::tick.invoke()
    }

    private fun updateToggleText() {
        binding.btnToggle.text =
            if (binding.skeletonCard.isSkeleton()) "Show Content" else "Show Skeleton"
    }

    private fun createColorCircle(color: Int, onClick: () -> Unit): View {
        val size = dp(44)
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = dp(8) }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(color)
                setStroke(dp(2), Color.parseColor("#CCCCCC"))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun updateSelection(row: LinearLayout, selectedIndex: Int) {
        for (i in 0 until row.childCount) setSelected(row.getChildAt(i), i == selectedIndex)
    }

    private fun setSelected(view: View, selected: Boolean) {
        (view.background as? GradientDrawable)?.setStroke(
            if (selected) dp(3) else dp(2),
            if (selected) Color.parseColor("#6C63FF") else Color.parseColor("#CCCCCC")
        )
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
