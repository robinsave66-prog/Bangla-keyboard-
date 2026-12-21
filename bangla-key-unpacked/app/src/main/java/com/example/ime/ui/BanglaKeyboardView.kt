package com.example.ime.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ime.layout.AlternateKey
import com.example.ime.layout.KeyAction
import com.example.ime.layout.KeySpec
import com.example.ime.layout.KeyboardLayoutSpec
import com.example.ime.theme.KeyboardThemePalette
import com.example.ime.theme.KeyboardThemePreset
import kotlin.math.max
import kotlin.math.min

/**
 * Native high-performance Canvas-rendered keyboard view reproducing the exact visual geometry,
 * rounded keys, icons, spacing, and Bengali typography of the four reference screenshots.
 */
class BanglaKeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    interface Listener {
        fun onKeyPressed(key: KeySpec)
        fun onAlternateSelected(alternate: AlternateKey)
        fun onGlobePressed()
        fun onGlobeLongPressed()
        fun onMicPressed()
        fun onShiftDoubleTapped()
    }

    data class KeyBounds(
        val key: KeySpec,
        val rect: RectF
    )

    var listener: Listener? = null

    private var layoutSpec: KeyboardLayoutSpec? = null
    private var palette: KeyboardThemePalette = KeyboardThemePalette.forPreset(KeyboardThemePreset.DARK_GREY)
    private var showBottomControlRow: Boolean = true
    private var isInteractivePreview: Boolean = false

    private val keyBoundsList = mutableListOf<KeyBounds>()
    private var globeRect = RectF()
    private var micRect = RectF()

    private var pressedKeyBounds: KeyBounds? = null
    private var pressedControl: String? = null // "globe" or "mic"
    private var activeAlternates: List<AlternateKey> = emptyList()
    private var alternatePopupRect = RectF()
    private var alternateItemRects = mutableListOf<RectF>()
    private var selectedAlternateIndex: Int = 0
    private var showingAlternates = false

    private var lastShiftTapTimeMs = 0L

    private val handler = Handler(Looper.getMainLooper())
    private var longPressRunnable: Runnable? = null
    private var repeatDeleteRunnable: Runnable? = null

    private val bengaliTypeface: Typeface = try {
        ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
    } catch (_: Exception) {
        Typeface.DEFAULT
    }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val keyTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = bengaliTypeface
    }
    private val smallTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = bengaliTypeface
    }
    private val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.RIGHT
        typeface = bengaliTypeface
    }
    private val iconStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val iconFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val popupPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        setShadowLayer(8f, 0f, 3f, 0x55000000)
    }
    private val popupHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        isClickable = true
        isFocusable = true
    }

    fun setKeyboardLayout(spec: KeyboardLayoutSpec) {
        layoutSpec = spec
        clearActiveTouchState()
        computeKeyBounds(width, height)
        requestLayout()
        invalidate()
    }

    fun setThemePalette(newPalette: KeyboardThemePalette) {
        palette = newPalette
        requestLayout()
        invalidate()
    }

    fun setShowBottomControlRow(show: Boolean) {
        showBottomControlRow = show
        requestLayout()
        invalidate()
    }

    fun setInteractivePreviewMode(enabled: Boolean) {
        isInteractivePreview = enabled
    }

    fun getCurrentKeyBounds(): List<KeyBounds> = keyBoundsList.toList()

    private fun dp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val spec = layoutSpec
        val rowCount = spec?.rows?.size ?: 4
        val baseRowHeightDp = 50f * palette.heightMultiplier
        val vGapDp = palette.keySpacingVerticalDp
        val topPadDp = 6f
        val bottomControlDp = if (showBottomControlRow) 44f else 8f
        val totalHeightDp = topPadDp + rowCount * baseRowHeightDp + max(0, rowCount - 1) * vGapDp + bottomControlDp
        val desiredHeight = dp(totalHeightDp).toInt()
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val hMode = MeasureSpec.getMode(heightMeasureSpec)
        val hSize = MeasureSpec.getSize(heightMeasureSpec)
        val measuredH = when (hMode) {
            MeasureSpec.EXACTLY -> hSize
            MeasureSpec.AT_MOST -> min(desiredHeight, hSize)
            else -> desiredHeight
        }
        setMeasuredDimension(w, measuredH)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        computeKeyBounds(w, h)
    }

    private fun computeKeyBounds(w: Int, h: Int) {
        keyBoundsList.clear()
        val spec = layoutSpec ?: return
        if (w <= 0 || h <= 0) return

        val sidePad = dp(4.5f)
        val topPad = dp(5f)
        val hGap = dp(palette.keySpacingHorizontalDp)
        val vGap = dp(palette.keySpacingVerticalDp)
        val bottomControlH = if (showBottomControlRow) dp(42f) else dp(6f)
        val availableH = (h - topPad - bottomControlH).coerceAtLeast(dp(120f))

        val rows = spec.rows
        val rowCount = rows.size.coerceAtLeast(1)
        val rowHeight = ((availableH - vGap * (rowCount - 1)) / rowCount).coerceAtLeast(dp(28f))

        val usableW = (w - sidePad * 2f).coerceAtLeast(100f)

        rows.forEachIndexed { rIdx, row ->
            val yTop = topPad + rIdx * (rowHeight + vGap)
            val yBottom = yTop + rowHeight
            val totalWeight = row.keys.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(1f)
            val totalGaps = hGap * (row.keys.size - 1).coerceAtLeast(0)
            val unitW = (usableW - totalGaps) / totalWeight

            // If row 2 of English has 9 keys (centered) vs 10 keys, still fill naturally or inset half unit
            var xCursor = sidePad
            if (row.keys.size == 9 && row.rowIndex == 1) {
                val inset = unitW * 0.45f
                val adjustedUnit = (usableW - inset * 2f - totalGaps) / totalWeight
                xCursor += inset
                row.keys.forEach { key ->
                    val keyW = adjustedUnit * key.weight
                    keyBoundsList.add(KeyBounds(key, RectF(xCursor, yTop, xCursor + keyW, yBottom)))
                    xCursor += keyW + hGap
                }
            } else {
                row.keys.forEach { key ->
                    val keyW = unitW * key.weight
                    keyBoundsList.add(KeyBounds(key, RectF(xCursor, yTop, xCursor + keyW, yBottom)))
                    xCursor += keyW + hGap
                }
            }
        }

        if (showBottomControlRow) {
            val ctrlTop = h - bottomControlH
            val ctrlSize = dp(46f)
            val spaceKey = keyBoundsList.firstOrNull { it.key.action == KeyAction.SPACE }
            if (spaceKey != null) {
                val originalRight = spaceKey.rect.right
                val globeWidth = dp(42f)
                val globeLeft = (originalRight - globeWidth)
                    .coerceAtLeast(spaceKey.rect.left + dp(36f))
                spaceKey.rect.right = globeLeft
                globeRect = RectF(globeLeft, spaceKey.rect.top, originalRight, spaceKey.rect.bottom)
            } else {
                globeRect = RectF()
            }
            micRect = RectF(w - dp(10f) - ctrlSize, ctrlTop, w - dp(10f), h.toFloat())
        } else {
            globeRect = RectF()
            micRect = RectF()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        bgPaint.color = palette.keyboardBackground
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val cornerR = dp(palette.cornerRadiusDp)

        for (kb in keyBoundsList) {
            val isPressed = pressedKeyBounds?.key?.id == kb.key.id
            val fillColor = when {
                kb.key.isSpecial -> if (isPressed) palette.specialKeyPressedBackground else palette.specialKeyBackground
                else -> if (isPressed) palette.keyPressedBackground else palette.keyBackground
            }
            keyPaint.color = fillColor
            canvas.drawRoundRect(kb.rect, cornerR, cornerR, keyPaint)
            drawKeyContent(canvas, kb)
        }

        if (showBottomControlRow) {
            drawGlobeIcon(canvas, globeRect, pressedControl == "globe")
            drawMicIcon(canvas, micRect, pressedControl == "mic")
        }

        if (showingAlternates && activeAlternates.isNotEmpty()) {
            drawAlternatesPopup(canvas)
        } else {
            val pressed = pressedKeyBounds
            if (pressed != null && pressed.key.action == KeyAction.CHARACTER && !isInteractivePreview) {
                drawKeyPreviewPopup(canvas, pressed)
            }
        }
    }

    private fun drawKeyContent(canvas: Canvas, kb: KeyBounds) {
        val key = kb.key
        val rect = kb.rect
        val cx = rect.centerX()
        val cy = rect.centerY()

        when (key.action) {
            KeyAction.SHIFT -> drawShiftIcon(canvas, rect, key.isShiftActive, key.isCapsLocked)
            KeyAction.BACKSPACE -> drawBackspaceIcon(canvas, rect)
            KeyAction.EMOJI -> drawEmojiIcon(canvas, rect)
            KeyAction.ENTER -> drawEnterIcon(canvas, rect)
            KeyAction.SPACE -> {
                val badge = key.cornerBadge
                if (!badge.isNullOrEmpty()) {
                    badgeTextPaint.color = palette.secondaryTextColor
                    badgeTextPaint.textSize = sp(11.5f)
                    canvas.drawText(
                        badge,
                        rect.right - dp(9f),
                        rect.bottom - dp(7f),
                        badgeTextPaint
                    )
                }
            }
            KeyAction.SWITCH_PAGE -> {
                smallTextPaint.color = palette.keyTextColor
                smallTextPaint.textSize = sp((palette.fontSizeSp * 0.78f).coerceIn(13f, 19f))
                val baseline = cy - (smallTextPaint.descent() + smallTextPaint.ascent()) / 2f
                canvas.drawText(key.displayLabel, cx, baseline, smallTextPaint)
            }
            KeyAction.CHARACTER -> {
                val label = key.displayLabel
                val scale = if (label.length >= 3 && !label.startsWith("\u25CC")) 0.85f else 1.0f
                keyTextPaint.color = palette.keyTextColor
                keyTextPaint.textSize = sp(palette.fontSizeSp * scale)
                val baseline = cy - (keyTextPaint.descent() + keyTextPaint.ascent()) / 2f
                canvas.drawText(label, cx, baseline, keyTextPaint)
            }
        }
    }

    private fun drawShiftIcon(canvas: Canvas, rect: RectF, active: Boolean, capsLocked: Boolean) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val s = min(rect.width(), rect.height()) * 0.25f

        val path = Path().apply {
            moveTo(cx, cy - s * 1.05f)
            lineTo(cx + s * 1.1f, cy + s * 0.05f)
            lineTo(cx + s * 0.48f, cy + s * 0.05f)
            lineTo(cx + s * 0.48f, cy + s * 0.92f)
            lineTo(cx - s * 0.48f, cy + s * 0.92f)
            lineTo(cx - s * 0.48f, cy + s * 0.05f)
            lineTo(cx - s * 1.1f, cy + s * 0.05f)
            close()
        }

        if (active) {
            iconFillPaint.color = palette.iconColor
            canvas.drawPath(path, iconFillPaint)
            if (capsLocked) {
                val barY = cy + s * 1.25f
                iconStrokePaint.color = palette.iconColor
                iconStrokePaint.strokeWidth = dp(2.0f)
                canvas.drawLine(cx - s * 0.55f, barY, cx + s * 0.55f, barY, iconStrokePaint)
            }
        } else {
            iconStrokePaint.color = palette.iconColor
            iconStrokePaint.strokeWidth = dp(2.0f)
            canvas.drawPath(path, iconStrokePaint)
        }
    }

    private fun drawBackspaceIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val w = dp(21f)
        val h = dp(15f)
        val left = cx - w * 0.52f
        val right = cx + w * 0.52f
        val top = cy - h * 0.5f
        val bottom = cy + h * 0.5f
        val tipW = dp(6.5f)

        val outline = Path().apply {
            moveTo(left + tipW, top)
            lineTo(right, top)
            lineTo(right, bottom)
            lineTo(left + tipW, bottom)
            lineTo(left, cy)
            close()
        }

        iconStrokePaint.color = palette.iconColor
        iconStrokePaint.strokeWidth = dp(1.8f)
        canvas.drawPath(outline, iconStrokePaint)

        val xSize = dp(3.6f)
        val xCx = cx + dp(2.2f)
        canvas.drawLine(xCx - xSize, cy - xSize, xCx + xSize, cy + xSize, iconStrokePaint)
        canvas.drawLine(xCx + xSize, cy - xSize, xCx - xSize, cy + xSize, iconStrokePaint)
    }

    private fun drawEmojiIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val r = dp(10.5f)

        iconFillPaint.color = palette.iconColor
        canvas.drawCircle(cx, cy, r, iconFillPaint)

        val cutoutColor = palette.specialKeyBackground
        val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cutoutColor
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx - r * 0.34f, cy - r * 0.18f, r * 0.14f, eyePaint)
        canvas.drawCircle(cx + r * 0.34f, cy - r * 0.18f, r * 0.14f, eyePaint)

        val smilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cutoutColor
            style = Paint.Style.STROKE
            strokeWidth = dp(1.7f)
            strokeCap = Paint.Cap.ROUND
        }
        val arcRect = RectF(cx - r * 0.48f, cy - r * 0.35f, cx + r * 0.48f, cy + r * 0.55f)
        canvas.drawArc(arcRect, 20f, 140f, false, smilePaint)
    }

    private fun drawEnterIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        iconStrokePaint.color = palette.iconColor
        iconStrokePaint.strokeWidth = dp(2.2f)

        val rightX = cx + dp(9f)
        val leftX = cx - dp(9f)
        val topY = cy - dp(4.5f)
        val botY = cy + dp(3.5f)

        val path = Path().apply {
            moveTo(rightX - dp(4f), topY)
            lineTo(rightX, topY)
            lineTo(rightX, botY)
            lineTo(leftX, botY)
        }
        canvas.drawPath(path, iconStrokePaint)

        val arrow = Path().apply {
            moveTo(leftX + dp(4.5f), botY - dp(4.5f))
            lineTo(leftX, botY)
            lineTo(leftX + dp(4.5f), botY + dp(4.5f))
        }
        canvas.drawPath(arrow, iconStrokePaint)
    }

    private fun drawGlobeIcon(canvas: Canvas, rect: RectF, pressed: Boolean) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val r = dp(12f)
        iconStrokePaint.color = if (pressed) palette.accentColor else palette.iconColor
        iconStrokePaint.strokeWidth = dp(1.6f)

        canvas.drawCircle(cx, cy, r, iconStrokePaint)
        canvas.drawOval(RectF(cx - r * 0.48f, cy - r, cx + r * 0.48f, cy + r), iconStrokePaint)
        canvas.drawLine(cx - r, cy, cx + r, cy, iconStrokePaint)
        canvas.drawLine(cx - r * 0.86f, cy - r * 0.48f, cx + r * 0.86f, cy - r * 0.48f, iconStrokePaint)
        canvas.drawLine(cx - r * 0.86f, cy + r * 0.48f, cx + r * 0.86f, cy + r * 0.48f, iconStrokePaint)
    }

    private fun drawMicIcon(canvas: Canvas, rect: RectF, pressed: Boolean) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        iconStrokePaint.color = if (pressed) palette.accentColor else palette.iconColor
        iconStrokePaint.strokeWidth = dp(1.8f)

        val capW = dp(8.5f)
        val capH = dp(13.5f)
        val capRect = RectF(cx - capW / 2f, cy - dp(10f), cx + capW / 2f, cy - dp(10f) + capH)
        canvas.drawRoundRect(capRect, capW / 2f, capW / 2f, iconStrokePaint)

        val arcRect = RectF(cx - dp(7.5f), cy - dp(5f), cx + dp(7.5f), cy + dp(6.5f))
        canvas.drawArc(arcRect, 0f, 180f, false, iconStrokePaint)

        canvas.drawLine(cx, cy + dp(6.5f), cx, cy + dp(11f), iconStrokePaint)
        canvas.drawLine(cx - dp(5f), cy + dp(11f), cx + dp(5f), cy + dp(11f), iconStrokePaint)
    }

    private fun drawKeyPreviewPopup(canvas: Canvas, kb: KeyBounds) {
        val r = kb.rect
        val popW = max(r.width() * 1.25f, dp(42f))
        val popH = dp(48f)
        val left = (r.centerX() - popW / 2f).coerceIn(dp(4f), width - popW - dp(4f))
        val top = (r.top - popH - dp(6f)).coerceAtLeast(dp(2f))
        val popRect = RectF(left, top, left + popW, top + popH)

        popupPaint.color = palette.popupBackground
        canvas.drawRoundRect(popRect, dp(10f), dp(10f), popupPaint)

        keyTextPaint.color = palette.popupTextColor
        keyTextPaint.textSize = sp(palette.fontSizeSp + 4f)
        val baseline = popRect.centerY() - (keyTextPaint.descent() + keyTextPaint.ascent()) / 2f
        canvas.drawText(kb.key.displayLabel, popRect.centerX(), baseline, keyTextPaint)
    }

    private fun drawAlternatesPopup(canvas: Canvas) {
        popupPaint.color = palette.popupBackground
        canvas.drawRoundRect(alternatePopupRect, dp(10f), dp(10f), popupPaint)

        alternateItemRects.forEachIndexed { idx, itemRect ->
            if (idx == selectedAlternateIndex) {
                popupHighlightPaint.color = palette.accentColor
                val inset = RectF(itemRect.left + dp(2f), itemRect.top + dp(2f), itemRect.right - dp(2f), itemRect.bottom - dp(2f))
                canvas.drawRoundRect(inset, dp(8f), dp(8f), popupHighlightPaint)
            }
            keyTextPaint.color = palette.popupTextColor
            keyTextPaint.textSize = sp(palette.fontSizeSp + 1f)
            val baseline = itemRect.centerY() - (keyTextPaint.descent() + keyTextPaint.ascent()) / 2f
            canvas.drawText(activeAlternates[idx].displayLabel, itemRect.centerX(), baseline, keyTextPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                cancelPendingRunnables()
                if (showBottomControlRow) {
                    if (globeRect.contains(x, y)) {
                        pressedControl = "globe"
                        scheduleGlobeLongPress()
                        invalidate()
                        return true
                    }
                    if (micRect.contains(x, y)) {
                        pressedControl = "mic"
                        invalidate()
                        return true
                    }
                }
                val hit = findKeyAt(x, y)
                pressedKeyBounds = hit
                if (hit != null) {
                    if (hit.key.action == KeyAction.BACKSPACE) {
                        scheduleBackspaceRepeat()
                    } else if (hit.key.alternates.isNotEmpty()) {
                        scheduleLongPressAlternates(hit)
                    }
                }
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (showingAlternates && alternateItemRects.isNotEmpty()) {
                    var bestIdx = selectedAlternateIndex
                    var minDist = Float.MAX_VALUE
                    alternateItemRects.forEachIndexed { idx, rect ->
                        val d = kotlin.math.abs(x - rect.centerX())
                        if (d < minDist) {
                            minDist = d
                            bestIdx = idx
                        }
                    }
                    if (bestIdx != selectedAlternateIndex) {
                        selectedAlternateIndex = bestIdx
                        invalidate()
                    }
                    return true
                }
                val newHit = findKeyAt(x, y)
                if (newHit?.key?.id != pressedKeyBounds?.key?.id) {
                    cancelPendingRunnables()
                    pressedKeyBounds = newHit
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                cancelPendingRunnables()
                if (showingAlternates && activeAlternates.isNotEmpty()) {
                    val chosen = activeAlternates.getOrNull(selectedAlternateIndex)
                    clearActiveTouchState()
                    invalidate()
                    if (chosen != null) {
                        listener?.onAlternateSelected(chosen)
                    }
                    return true
                }

                when (pressedControl) {
                    "globe" -> {
                        clearActiveTouchState()
                        invalidate()
                        listener?.onGlobePressed()
                        return true
                    }
                    "mic" -> {
                        clearActiveTouchState()
                        invalidate()
                        listener?.onMicPressed()
                        return true
                    }
                }

                val released = pressedKeyBounds
                clearActiveTouchState()
                invalidate()

                if (released != null) {
                    if (released.key.action == KeyAction.SHIFT) {
                        val now = System.currentTimeMillis()
                        if (now - lastShiftTapTimeMs < 350L) {
                            lastShiftTapTimeMs = 0L
                            listener?.onShiftDoubleTapped()
                            return true
                        }
                        lastShiftTapTimeMs = now
                    }
                    listener?.onKeyPressed(released.key)
                }
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                cancelPendingRunnables()
                clearActiveTouchState()
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun findKeyAt(x: Float, y: Float): KeyBounds? {
        keyBoundsList.firstOrNull { it.rect.contains(x, y) }?.let { return it }
        // Slight vertical/horizontal forgiveness for fast typing between gaps
        val pad = dp(4f)
        return keyBoundsList.firstOrNull {
            x >= it.rect.left - pad && x <= it.rect.right + pad &&
                y >= it.rect.top - pad && y <= it.rect.bottom + pad
        }
    }

    private fun scheduleLongPressAlternates(kb: KeyBounds) {
        val r = Runnable {
            val alts = kb.key.alternates
            if (alts.isNotEmpty()) {
                activeAlternates = alts
                showingAlternates = true
                selectedAlternateIndex = 0
                buildAlternatesPopupBounds(kb.rect, alts.size)
                invalidate()
            }
        }
        longPressRunnable = r
        handler.postDelayed(r, 380L)
    }

    private fun scheduleGlobeLongPress() {
        val r = Runnable {
            pressedControl = null
            invalidate()
            listener?.onGlobeLongPressed()
        }
        longPressRunnable = r
        handler.postDelayed(r, 450L)
    }

    private fun scheduleBackspaceRepeat() {
        val bsKey = pressedKeyBounds?.key ?: return
        val repeater = object : Runnable {
            override fun run() {
                if (pressedKeyBounds?.key?.action == KeyAction.BACKSPACE) {
                    listener?.onKeyPressed(bsKey)
                    handler.postDelayed(this, 65L)
                }
            }
        }
        repeatDeleteRunnable = repeater
        handler.postDelayed(repeater, 420L)
    }

    private fun buildAlternatesPopupBounds(anchor: RectF, count: Int) {
        alternateItemRects.clear()
        val itemW = dp(38f)
        val itemH = dp(46f)
        val totalW = itemW * count + dp(8f)
        val left = (anchor.centerX() - totalW / 2f).coerceIn(dp(4f), (width - totalW - dp(4f)).coerceAtLeast(dp(4f)))
        val top = (anchor.top - itemH - dp(8f)).coerceAtLeast(dp(2f))
        alternatePopupRect = RectF(left, top, left + totalW, top + itemH)
        for (i in 0 until count) {
            val l = left + dp(4f) + i * itemW
            alternateItemRects.add(RectF(l, top + dp(2f), l + itemW, top + itemH - dp(2f)))
        }
    }

    private fun cancelPendingRunnables() {
        longPressRunnable?.let { handler.removeCallbacks(it) }
        repeatDeleteRunnable?.let { handler.removeCallbacks(it) }
        longPressRunnable = null
        repeatDeleteRunnable = null
    }

    private fun clearActiveTouchState() {
        pressedKeyBounds = null
        pressedControl = null
        showingAlternates = false
        activeAlternates = emptyList()
        alternateItemRects.clear()
    }
}
