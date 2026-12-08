package com.pemmob.schedulyy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pemmob.schedulyy.ui.theme.AlertRoseBg
import com.pemmob.schedulyy.ui.theme.ButterWarm
import com.pemmob.schedulyy.ui.theme.InkCharcoal
import com.pemmob.schedulyy.ui.theme.PaperCream
import com.pemmob.schedulyy.ui.theme.SkyPowder
import com.pemmob.schedulyy.ui.theme.SlateBlue
import com.pemmob.schedulyy.ui.theme.SlateBlueDeep

enum class CalendarBuddyMood {
    SIAP,
    SEMANGAT,
    BANGGA,
    FOKUS,
    TELAT,
    GAGAL,
    SANTAI,
    KAGUM,
    PENASARAN,
    MENUNGGU
}

@Composable
fun CalendarBuddyMascot(
    mood: CalendarBuddyMood,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    capColor: Color? = null,
    showBlush: Boolean = size >= 72.dp
) {
    val resolvedCap = capColor ?: when (mood) {
        CalendarBuddyMood.TELAT, CalendarBuddyMood.GAGAL -> AlertRoseBg
        CalendarBuddyMood.SIAP, CalendarBuddyMood.SEMANGAT, CalendarBuddyMood.BANGGA -> SlateBlue
        else -> SkyPowder
    }

    Canvas(modifier = modifier.size(width = size, height = size * 0.96f)) {
        val w = this.size.width
        val h = this.size.height

        // Leave room at top for the two yellow binder rings.
        val bodyTop = h * 0.10f
        val bodyH = h - bodyTop
        val bodyR = w * 0.25f
        val outlineStroke = (w * 0.045f).coerceAtLeast(1.5.dp.toPx())
        val capHeight = bodyH * 0.27f

        val bodyPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, bodyTop, w, bodyTop + bodyH),
                    cornerRadius = CornerRadius(bodyR, bodyR)
                )
            )
        }

        drawPath(path = bodyPath, color = PaperCream)

        clipPath(bodyPath) {
            drawRect(
                color = resolvedCap,
                topLeft = Offset(0f, bodyTop),
                size = Size(w, capHeight)
            )
            drawLine(
                color = SlateBlueDeep,
                start = Offset(0f, bodyTop + capHeight),
                end = Offset(w, bodyTop + capHeight),
                strokeWidth = outlineStroke
            )
        }

        drawPath(
            path = bodyPath,
            color = SlateBlueDeep,
            style = Stroke(width = outlineStroke)
        )

        // Two warm butter binder rings straddling the top edge.
        val ringW = w * 0.125f
        val ringH = h * 0.20f
        val ringTop = h * 0.01f
        val ringRadius = CornerRadius(ringW * 0.5f, ringW * 0.5f)
        val leftRingX = w * 0.21f
        val rightRingX = w - w * 0.21f - ringW

        listOf(leftRingX, rightRingX).forEach { rx ->
            drawRoundRect(
                color = ButterWarm,
                topLeft = Offset(rx, ringTop),
                size = Size(ringW, ringH),
                cornerRadius = ringRadius
            )
            drawRoundRect(
                color = SlateBlueDeep,
                topLeft = Offset(rx, ringTop),
                size = Size(ringW, ringH),
                cornerRadius = ringRadius,
                style = Stroke(width = outlineStroke)
            )
        }

        drawMascotFace(
            mood = mood,
            w = w,
            faceTop = bodyTop + capHeight,
            faceH = bodyH - capHeight,
            showBlush = showBlush
        )
    }
}

private fun DrawScope.drawMascotFace(
    mood: CalendarBuddyMood,
    w: Float,
    faceTop: Float,
    faceH: Float,
    showBlush: Boolean
) {
    val ink = InkCharcoal
    val coral = Color(0xFFE87676)
    val eyeY = faceTop + faceH * 0.38f
    val eyeLx = w * 0.30f
    val eyeRx = w * 0.70f
    val dotRx = w * 0.056f
    val dotRy = w * 0.061f
    val strokeW = (w * 0.044f).coerceAtLeast(1.5.dp.toPx())

    if (showBlush) {
        val blushY = faceTop + faceH * 0.56f
        val blushW = w * 0.11f
        val blushH = w * 0.055f
        val blushColor = Color(0xFFFADAD8)
        drawOval(blushColor, topLeft = Offset(w * 0.14f, blushY), size = Size(blushW, blushH))
        drawOval(blushColor, topLeft = Offset(w * 0.75f, blushY), size = Size(blushW, blushH))
    }

    when (mood) {
        CalendarBuddyMood.SIAP -> {
            drawDotEye(eyeLx, eyeY, dotRx, dotRy, ink)
            drawDotEye(eyeRx, eyeY, dotRx, dotRy, ink)
            drawOpenDMouth(w * 0.5f, faceTop + faceH * 0.62f, w * 0.24f, faceH * 0.27f, strokeW, coral, ink)
        }
        CalendarBuddyMood.SEMANGAT -> {
            drawChevronRight(eyeLx, eyeY, w * 0.055f, strokeW, ink)
            drawDotEye(eyeRx, eyeY, dotRx, dotRy, ink)
            drawUSmile(w * 0.5f, faceTop + faceH * 0.56f, w * 0.19f, faceH * 0.13f, strokeW, ink)
        }
        CalendarBuddyMood.BANGGA -> {
            drawChevronRight(eyeLx, eyeY, w * 0.055f, strokeW, ink)
            drawChevronLeft(eyeRx, eyeY, w * 0.055f, strokeW, ink)
            drawUSmile(w * 0.5f, faceTop + faceH * 0.56f, w * 0.19f, faceH * 0.13f, strokeW, ink)
        }
        CalendarBuddyMood.FOKUS -> {
            val browY = eyeY - dotRy - w * 0.055f
            drawLine(ink, Offset(eyeLx - dotRx * 1.1f, browY), Offset(eyeLx + dotRx * 1.3f, browY + w * 0.05f), strokeW, StrokeCap.Round)
            drawLine(ink, Offset(eyeRx + dotRx * 1.1f, browY), Offset(eyeRx - dotRx * 1.3f, browY + w * 0.05f), strokeW, StrokeCap.Round)
            drawDotEye(eyeLx, eyeY + w * 0.02f, dotRx, dotRy, ink)
            drawDotEye(eyeRx, eyeY + w * 0.02f, dotRx, dotRy, ink)
            drawFrown(w * 0.5f, faceTop + faceH * 0.63f, w * 0.17f, faceH * 0.11f, strokeW, ink)
        }
        CalendarBuddyMood.TELAT -> {
            val browY = eyeY - dotRy - w * 0.05f
            drawLine(ink, Offset(eyeLx - dotRx * 1.2f, browY + w * 0.045f), Offset(eyeLx + dotRx * 1.1f, browY), strokeW * 0.9f, StrokeCap.Round)
            drawLine(ink, Offset(eyeRx - dotRx * 1.1f, browY), Offset(eyeRx + dotRx * 1.2f, browY + w * 0.045f), strokeW * 0.9f, StrokeCap.Round)
            drawDotEye(eyeLx, eyeY + w * 0.015f, dotRx * 0.94f, dotRy * 0.94f, ink)
            drawDotEye(eyeRx, eyeY + w * 0.015f, dotRx * 0.94f, dotRy * 0.94f, ink)
            drawFrown(w * 0.5f, faceTop + faceH * 0.63f, w * 0.18f, faceH * 0.11f, strokeW, ink)

            val dropX = w * 0.79f
            val dropY = faceTop + faceH * 0.49f
            val dropW = w * 0.085f
            val dropH = w * 0.135f
            val dropPath = Path().apply {
                moveTo(dropX, dropY)
                cubicTo(dropX, dropY, dropX + dropW * 0.5f, dropY + dropH * 0.46f, dropX + dropW * 0.5f, dropY + dropH * 0.69f)
                cubicTo(dropX + dropW * 0.5f, dropY + dropH * 0.88f, dropX + dropW * 0.28f, dropY + dropH, dropX, dropY + dropH)
                cubicTo(dropX - dropW * 0.28f, dropY + dropH, dropX - dropW * 0.5f, dropY + dropH * 0.88f, dropX - dropW * 0.5f, dropY + dropH * 0.69f)
                cubicTo(dropX - dropW * 0.5f, dropY + dropH * 0.46f, dropX, dropY, dropX, dropY)
                close()
            }
            drawPath(dropPath, color = Color(0xFF7BB3E0))
        }
        CalendarBuddyMood.GAGAL -> {
            drawXEye(eyeLx, eyeY, w * 0.052f, strokeW, ink)
            drawXEye(eyeRx, eyeY, w * 0.052f, strokeW, ink)
            val mx = w * 0.5f
            val mw = w * 0.22f
            val my = faceTop + faceH * 0.62f
            val mh = faceH * 0.11f
            val zig = Path().apply {
                moveTo(mx - mw * 0.5f, my + mh * 0.5f)
                lineTo(mx - mw * 0.25f, my)
                lineTo(mx, my + mh)
                lineTo(mx + mw * 0.25f, my)
                lineTo(mx + mw * 0.5f, my + mh * 0.5f)
            }
            drawPath(zig, color = ink, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        CalendarBuddyMood.SANTAI -> {
            drawRainbowEye(eyeLx, eyeY, w * 0.075f, strokeW, ink)
            drawRainbowEye(eyeRx, eyeY, w * 0.075f, strokeW, ink)
            drawUSmile(w * 0.5f, faceTop + faceH * 0.56f, w * 0.18f, faceH * 0.13f, strokeW, ink)
        }
        CalendarBuddyMood.KAGUM -> {
            drawDotEye(eyeLx, eyeY, dotRx, dotRy, ink)
            drawDotEye(eyeRx, eyeY, dotRx, dotRy, ink)
            val mw = w * 0.22f
            val mh = faceH * 0.19f
            val mx = w * 0.5f - mw * 0.5f
            val my = faceTop + faceH * 0.52f
            val gaspPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(mx, my, mx + mw, my + mh),
                        topLeft = CornerRadius(mw * 0.5f, mw * 0.5f),
                        topRight = CornerRadius(mw * 0.5f, mw * 0.5f),
                        bottomLeft = CornerRadius(mw * 0.22f, mw * 0.22f),
                        bottomRight = CornerRadius(mw * 0.22f, mw * 0.22f)
                    )
                )
            }
            drawPath(gaspPath, color = coral)
            drawPath(gaspPath, color = ink, style = Stroke(width = strokeW))
        }
        CalendarBuddyMood.PENASARAN -> {
            drawDotEye(eyeLx, eyeY, dotRx, dotRy, ink)
            drawDotEye(eyeRx, eyeY, dotRx, dotRy, ink)
            val mx = w * 0.5f
            val my = faceTop + faceH * 0.56f
            val mw = w * 0.20f
            val mh = faceH * 0.14f
            val cat = Path().apply {
                moveTo(mx - mw * 0.5f, my)
                cubicTo(mx - mw * 0.4f, my + mh, mx - mw * 0.1f, my + mh, mx, my + mh * 0.25f)
                cubicTo(mx + mw * 0.1f, my + mh, mx + mw * 0.4f, my + mh, mx + mw * 0.5f, my)
            }
            drawPath(cat, color = ink, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        CalendarBuddyMood.MENUNGGU -> {
            val lidW = w * 0.16f
            val eyeH = w * 0.08f
            listOf(eyeLx, eyeRx).forEach { cx ->
                drawLine(
                    color = ink,
                    start = Offset(cx - lidW * 0.5f, eyeY - eyeH * 0.25f),
                    end = Offset(cx + lidW * 0.5f, eyeY - eyeH * 0.25f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawArc(
                    color = ink,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.055f, eyeY - w * 0.055f),
                    size = Size(w * 0.11f, w * 0.11f)
                )
            }
            val mw = w * 0.18f
            val my = faceTop + faceH * 0.65f
            drawLine(
                color = ink,
                start = Offset(w * 0.5f - mw * 0.5f, my),
                end = Offset(w * 0.5f + mw * 0.5f, my),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawDotEye(cx: Float, cy: Float, rx: Float, ry: Float, color: Color) {
    drawOval(color = color, topLeft = Offset(cx - rx, cy - ry), size = Size(rx * 2f, ry * 2f))
}

private fun DrawScope.drawChevronRight(cx: Float, cy: Float, r: Float, strokeW: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx - r, cy - r * 0.9f)
        lineTo(cx + r, cy)
        lineTo(cx - r, cy + r * 0.9f)
    }
    drawPath(path, color = color, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawChevronLeft(cx: Float, cy: Float, r: Float, strokeW: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx + r, cy - r * 0.9f)
        lineTo(cx - r, cy)
        lineTo(cx + r, cy + r * 0.9f)
    }
    drawPath(path, color = color, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawRainbowEye(cx: Float, cy: Float, halfW: Float, strokeW: Float, color: Color) {
    val h = halfW * 0.72f
    val path = Path().apply {
        moveTo(cx - halfW, cy + h * 0.4f)
        cubicTo(cx - halfW * 0.5f, cy - h, cx + halfW * 0.5f, cy - h, cx + halfW, cy + h * 0.4f)
    }
    drawPath(path, color = color, style = Stroke(width = strokeW, cap = StrokeCap.Round))
}

private fun DrawScope.drawXEye(cx: Float, cy: Float, r: Float, strokeW: Float, color: Color) {
    drawLine(color, Offset(cx - r, cy - r), Offset(cx + r, cy + r), strokeW, StrokeCap.Round)
    drawLine(color, Offset(cx + r, cy - r), Offset(cx - r, cy + r), strokeW, StrokeCap.Round)
}

private fun DrawScope.drawUSmile(cx: Float, topY: Float, mw: Float, mh: Float, strokeW: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx - mw * 0.5f, topY)
        cubicTo(cx - mw * 0.3f, topY + mh, cx + mw * 0.3f, topY + mh, cx + mw * 0.5f, topY)
    }
    drawPath(path, color = color, style = Stroke(width = strokeW, cap = StrokeCap.Round))
}

private fun DrawScope.drawFrown(cx: Float, topY: Float, mw: Float, mh: Float, strokeW: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx - mw * 0.5f, topY + mh)
        cubicTo(cx - mw * 0.3f, topY, cx + mw * 0.3f, topY, cx + mw * 0.5f, topY + mh)
    }
    drawPath(path, color = color, style = Stroke(width = strokeW, cap = StrokeCap.Round))
}

private fun DrawScope.drawOpenDMouth(
    cx: Float,
    topY: Float,
    mw: Float,
    mh: Float,
    strokeW: Float,
    coral: Color,
    ink: Color
) {
    val mx = cx - mw * 0.5f
    val path = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(mx, topY, mx + mw, topY + mh),
                topLeft = CornerRadius(mw * 0.16f, mw * 0.16f),
                topRight = CornerRadius(mw * 0.16f, mw * 0.16f),
                bottomLeft = CornerRadius(mw * 0.5f, mw * 0.5f),
                bottomRight = CornerRadius(mw * 0.5f, mw * 0.5f)
            )
        )
    }
    clipPath(path) {
        drawRect(color = coral, topLeft = Offset(mx, topY), size = Size(mw, mh))
        drawRect(
            color = Color.White,
            topLeft = Offset(mx + strokeW * 0.6f, topY + strokeW * 0.6f),
            size = Size(mw - strokeW * 1.2f, mh * 0.30f)
        )
    }
    drawPath(path = path, color = ink, style = Stroke(width = strokeW))
}
