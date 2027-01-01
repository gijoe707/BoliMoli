package com.openpaperlabs.bolimoli.feature.tracing

import com.openpaperlabs.bolimoli.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.core.content.res.ResourcesCompat
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.ui.theme.BoliGuideBase
import com.openpaperlabs.bolimoli.ui.theme.BoliGuideLine
import com.openpaperlabs.bolimoli.ui.theme.BoliGuideMid
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccess
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Region
import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.core.curriculum.NormalizedPoint
import kotlin.math.hypot
import kotlin.math.min
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.TryAgainContainer
import com.openpaperlabs.bolimoli.ui.theme.TryAgainInk

/** Finger tolerance: the width of the band around the outline of the letter. */
private val CORRIDOR = 24.dp
private val MIN_STROKE_LENGTH = 64.dp

private enum class TracingResult {
    SUCCESS,
    TOO_SHORT,
    TOO_MUCH_OUTSIDE,
    INCOMPLETE_COVERAGE
}

/** Where the letter stands on a canvas of one size, and how far from it a finger may stray. */
private class LetterShape(
    letterText: String,
    val width: Float,
    val height: Float,
    typeface: Typeface,
    fontVariation: String?,
    corridorPx: Float
) {
    val textSize = min(width, height) * 0.52f
    val textY: Float
    val bounds = RectF()
    val corridor = Region()

    init {
        val textPaint = letterPaint(typeface, fontVariation, textSize)
        val fontMetrics = textPaint.fontMetrics
        textY = height * 0.475f + (fontMetrics.descent - fontMetrics.ascent) / 2f - fontMetrics.descent

        val glyphPath = AndroidPath()
        textPaint.getTextPath(letterText, 0, letterText.length, width / 2f, textY, glyphPath)
        glyphPath.computeBounds(bounds, true)

        // Widen the outline of the letter to the corridor a finger may stay in
        val strokePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = corridorPx
        }
        val tolerancePath = AndroidPath()
        strokePaint.getFillPath(glyphPath, tolerancePath)
        corridor.setPath(tolerancePath, Region(0, 0, width.toInt(), height.toInt()))
    }
}

private fun letterPaint(typeface: Typeface, fontVariation: String?, size: Float) = Paint().apply {
    textSize = size
    textAlign = Paint.Align.CENTER
    isAntiAlias = true
    this.typeface = typeface
    if (fontVariation != null) fontVariationSettings = fontVariation
}

private fun evaluateTracing(
    shape: LetterShape,
    allStrokes: List<List<Offset>>,
    minLengthPx: Float
): TracingResult {
    var totalLen = 0f
    val allPoints = mutableListOf<Offset>()
    for (stroke in allStrokes) {
        allPoints.addAll(stroke)
        for (i in 0 until stroke.size - 1) {
            val p1 = stroke[i]
            val p2 = stroke[i + 1]
            totalLen += hypot(p2.x - p1.x, p2.y - p1.y)
        }
    }

    if (totalLen < minLengthPx || allPoints.size < 5) {
        return TracingResult.TOO_SHORT
    }

    var outsideCount = 0
    val numGridCols = 4
    val numGridRows = 4
    val touchedGrid = BooleanArray(numGridCols * numGridRows)
    val boundsW = shape.bounds.width().coerceAtLeast(1f)
    val boundsH = shape.bounds.height().coerceAtLeast(1f)

    for (p in allPoints) {
        if (shape.corridor.contains(p.x.toInt(), p.y.toInt())) {
            val col = (((p.x - shape.bounds.left) / boundsW) * numGridCols).toInt().coerceIn(0, numGridCols - 1)
            val row = (((p.y - shape.bounds.top) / boundsH) * numGridRows).toInt().coerceIn(0, numGridRows - 1)
            touchedGrid[row * numGridCols + col] = true
        } else {
            outsideCount++
        }
    }

    // Reject if more than 20% of drawing points land outside the letter tolerance corridor
    if (outsideCount.toFloat() / allPoints.size > 0.20f) {
        return TracingResult.TOO_MUCH_OUTSIDE
    }

    // Reject if less than 4 grid cells of the letter bounds were covered
    if (touchedGrid.count { it } < 4) {
        return TracingResult.INCOMPLETE_COVERAGE
    }

    return TracingResult.SUCCESS
}

@Composable
fun TracingCanvas(
    letterText: String,
    templateStrokes: List<List<NormalizedPoint>> = emptyList(),
    showTemplate: Boolean = true,
    onTraceCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userPaths = remember { mutableStateListOf<List<Offset>>() }
    var currentPath by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var isVerified by remember { mutableStateOf(false) }
    var hintVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var validationError by remember { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(Size.Zero) }

    val activeTemplate = showTemplate || hintVisible

    // The same font the letter is shown in elsewhere: Tamil has a bundled one, other scripts use the phone's
    val tamil = letterText.any { it in '\u0B80'..'\u0BFF' }
    val typeface = remember(tamil) {
        (if (tamil) ResourcesCompat.getFont(context, R.font.noto_sans_tamil) else null) ?: Typeface.DEFAULT_BOLD
    }
    val fontVariation = if (tamil) "'wght' 700" else null

    // Sizes are in dp, so that tracing is as forgiving on a dense screen as on a coarse one
    val density = LocalDensity.current
    val corridorPx = with(density) { CORRIDOR.toPx() }
    val minLengthPx = with(density) { MIN_STROKE_LENGTH.toPx() }
    val shape = remember(letterText, canvasSize, typeface, corridorPx) {
        if (canvasSize.width <= 0f || canvasSize.height <= 0f) null
        else LetterShape(letterText, canvasSize.width, canvasSize.height, typeface, fontVariation, corridorPx)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.ui_trace_me),
                    fontFamily = KidsLatin,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = BoliTextPrimaryLight
                )
                Text(
                    text = stringResource(if (showTemplate) R.string.ui_trace_over else R.string.ui_trace_free),
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )
            }

            if (!showTemplate) {
                KidsButton(
                    label = stringResource(if (hintVisible) R.string.ui_hide_hint else R.string.ui_show_hint),
                    onClick = { hintVisible = !hintVisible },
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .widthIn(max = 180.dp),
                    container = Color.White,
                    lip = StageLip,
                    contentColor = BoliPurple
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Canvas container box
        KidsStage(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            expand = true
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    currentPath = listOf(offset)
                                    validationError = null
                                },
                                onDrag = { change, _ ->
                                    currentPath = currentPath + change.position
                                },
                                onDragEnd = {
                                    if (currentPath.isNotEmpty()) {
                                        userPaths.add(currentPath)
                                        currentPath = emptyList()
                                    }
                                }
                            )
                        }
                ) {
                    canvasSize = size
                    val width = size.width
                    val height = size.height

                    // 1. Draw Writing Baseline & Guide Lines
                    val topGuideY = height * 0.2f
                    val baselineY = height * 0.75f
                    val midLineY = height * 0.475f

                    val lineStyle = Stroke(
                        width = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                    drawLine(BoliGuideLine, Offset(0f, topGuideY), Offset(width, topGuideY), strokeWidth = 2f, pathEffect = lineStyle.pathEffect)
                    drawLine(BoliGuideMid, Offset(0f, midLineY), Offset(width, midLineY), strokeWidth = 2f, pathEffect = lineStyle.pathEffect)
                    drawLine(BoliGuideBase, Offset(0f, baselineY), Offset(width, baselineY), strokeWidth = 4f)

                    // 2. Draw Template Guide Outline (Native Canvas Text Glyph Outline)
                    if (activeTemplate) {
                        val textPaint = letterPaint(typeface, fontVariation, min(width, height) * 0.52f).apply {
                            color = android.graphics.Color.argb(120, 103, 80, 164)
                            style = Paint.Style.STROKE
                            strokeWidth = 3.dp.toPx()
                            pathEffect = DashPathEffect(floatArrayOf(6.dp.toPx(), 4.5.dp.toPx()), 0f)
                        }

                        val fontMetrics = textPaint.fontMetrics
                        val textY = midLineY + (fontMetrics.descent - fontMetrics.ascent) / 2f - fontMetrics.descent
                        drawContext.canvas.nativeCanvas.drawText(
                            letterText,
                            width / 2f,
                            textY,
                            textPaint
                        )
                    }

                    // 3. Draw User Traced Lines
                    val allUserStrokes = userPaths + listOfNotNull(currentPath.takeIf { it.isNotEmpty() })
                    for (userStroke in allUserStrokes) {
                        if (userStroke.size >= 2) {
                            val path = Path()
                            path.moveTo(userStroke[0].x, userStroke[0].y)
                            for (i in 1 until userStroke.size) {
                                path.lineTo(userStroke[i].x, userStroke[i].y)
                            }
                            drawPath(
                                path = path,
                                color = if (isVerified) BoliSuccess else BoliPurple,
                                style = Stroke(
                                    width = 10.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }

                // In Freehand mode, show a small reference badge in the top right corner
                if (!showTemplate) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = BoliPurpleContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BoliPurple)
                    ) {
                        Text(
                            text = letterText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = BoliPurple
                        )
                    }
                }
            }
        }

        if (validationError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = validationError!!,
                color = TryAgainInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(TryAgainContainer, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KidsButton(
                label = stringResource(R.string.ui_clear),
                onClick = {
                    userPaths.clear()
                    currentPath = emptyList()
                    isVerified = false
                    validationError = null
                },
                modifier = Modifier.weight(1f),
                container = Color.White,
                lip = StageLip,
                contentColor = BoliPurple
            )

            KidsButton(
                label = stringResource(R.string.ui_check),
                onClick = {
                    val allStrokes = userPaths + listOfNotNull(currentPath.takeIf { it.isNotEmpty() })
                    val result = shape?.let { evaluateTracing(it, allStrokes, minLengthPx) } ?: TracingResult.TOO_SHORT

                    when (result) {
                        TracingResult.SUCCESS -> {
                            validationError = null
                            isVerified = true
                            onTraceCompleted()
                        }
                        TracingResult.TOO_SHORT -> {
                            validationError = context.getString(R.string.ui_trace_more)
                        }
                        TracingResult.TOO_MUCH_OUTSIDE -> {
                            validationError = context.getString(R.string.ui_trace_outside)
                        }
                        TracingResult.INCOMPLETE_COVERAGE -> {
                            validationError = context.getString(R.string.ui_trace_cover)
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
