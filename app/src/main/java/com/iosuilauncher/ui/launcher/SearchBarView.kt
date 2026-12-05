package com.iosuilauncher.ui.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView

class SearchBarView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : FrameLayout(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val editText = EditText(context)
    private var animationProgress = 0f
    private var isOpen = false
    private val cornerRadius = dp(18f)
    private val height = dp(44f)

    private var onSearch: ((String) -> Unit)? = null
    private var onFocusChange: ((Boolean) -> Unit)? = null

    init {
        setWillNotDraw(false)
        editText.apply {
            background = null; hint = "Search"; textSize = dp(16f)
            textColor = 0xFFFFFFFF; hintTextColor = 0x88FFFFFF
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            inputType = EditorInfo.TYPE_TEXT_VARIATION_FILTER
            layoutParams = FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT).apply {
                leftMargin = dp(52).toInt(); rightMargin = dp(52).toInt()
                gravity = android.view.Gravity.CENTER_VERTICAL
            }
            setOnEditorActionListener { _, a, _ -> if (a == EditorInfo.IME_ACTION_SEARCH) { onSearch?.invoke(text.toString()); clearFocus(); true } else false }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, s: Int, c: Int, a: Int) {}
                override fun onTextChanged(s: CharSequence?, s: Int, b: Int, c: Int) { onSearch?.invoke(s.toString()) }
                override fun afterTextChanged(s: Editable?) {}
            })
            setOnFocusChangeListener { _, f -> onFocusChange?.invoke(f) }
        }
        addView(editText)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (animationProgress <= 0f) return
        val r = RectF(0f, 0f, width.toFloat(), height.toFloat())
        paint.color = 0x1A1A1A.toInt(); paint.alpha = (220 * animationProgress).toInt()
        canvas.drawRoundRect(r, cornerRadius, cornerRadius, paint)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = dp(0.5f); paint.color = 0x33FFFFFF.toInt(); paint.alpha = (255 * animationProgress).toInt()
        canvas.drawRoundRect(r, cornerRadius, cornerRadius, paint)
        paint.style = Paint.Style.FILL
    }

    override fun onMeasure(w: Int, h: Int) { super.onMeasure(w, h); setMeasuredDimension(measuredWidth, height.toInt()) }

    fun animateOpen() { if (isOpen) return; isOpen = true; visibility = View.VISIBLE; editText.requestFocus()
        ValueAnimator.ofFloat(animationProgress, 1f).apply { duration = 300; interpolator = DecelerateInterpolator(1.5f); addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }.start() }
        postDelayed({ (context.getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager).showSoftInput(editText, 0) }, 150)
    }
    fun animateClose() { if (!isOpen) return; isOpen = false; editText.clearFocus(); editText.text.clear(); (context.getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager).hideSoftInputFromWindow(editText.windowToken, 0)
        ValueAnimator.ofFloat(animationProgress, 0f).apply { duration = 200; interpolator = DecelerateInterpolator(1.5f); addUpdateListener { animationProgress = it.animatedValue as Float; invalidate() }; addListener(object : android.animation.AnimatorListenerAdapter() { override fun onAnimationEnd(a: android.animation.Animator?) { visibility = View.GONE } }).start() }
    }

    fun setOnSearchListener(l: (String) -> Unit) { onSearch = l }
    fun setOnFocusChangeListener(l: (Boolean) -> Unit) { onFocusChange = l }
    private fun dp(v: Float) = v * resources.displayMetrics.density
}