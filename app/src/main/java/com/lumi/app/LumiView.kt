package com.lumi.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.sin

class LumiView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val box = RectF()
    private val startTime = System.currentTimeMillis()
    private var happyUntil = 0L

    private val cGray = 0xFF98A3B1.toInt()
    private val cDark = 0xFF6F7A89.toInt()
    private val cMid = 0xFF8E98A6.toInt()
    private val cSaddle = 0xFF7F8A99.toInt()
    private val cWhite = 0xFFF2F5F8.toInt()
    private val cBelly = 0xFFEEF2F6.toInt()
    private val cNose = 0xFF2A3038.toInt()
    private val cEyeRing = 0xFF2FB5AD.toInt()
    private val cEye = 0xFF7BE8DC.toInt()
    private val cPupil = 0xFF12303A.toInt()
    private val cInk = 0xFF26323E.toInt()

    private fun oval(c: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, color: Int) {
        paint.style = Paint.Style.FILL
        paint.color = color
        box.set(cx - rx, cy - ry, cx + rx, cy + ry)
        c.drawOval(box, paint)
    }

    private fun triangle(
        c: Canvas, color: Int,
        x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float
    ) {
        paint.style = Paint.Style.FILL
        paint.color = color
        path.reset()
        path.moveTo(x1, y1)
        path.lineTo(x2, y2)
        path.lineTo(x3, y3)
        path.close()
        c.drawPath(path, paint)
    }

    private fun leg(c: Canvas, x: Float, bob: Float, color: Int) {
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = 14f
        paint.color = color
        c.drawLine(x, -48f + bob, x, -10f + bob, paint)
        oval(c, x, -6f + bob, 9f, 7f, cBelly)
    }

    private fun eye(c: Canvas, x: Float, y: Float, closed: Boolean, look: Float) {
        if (closed) {
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeWidth = 3f
            paint.color = cInk
            box.set(x - 6f, y - 3f, x + 6f, y + 9f)
            c.drawArc(box, 198f, 144f, false, paint)
        } else {
            oval(c, x, y, 9f, 10f, cEyeRing)
            oval(c, x, y, 7.4f, 8.4f, cEye)
            oval(c, x + look, y, 4f, 4.8f, cPupil)
            oval(c, x + look - 2f, y - 3f, 2f, 2f, 0xFFFFFFFF.toInt())
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = System.currentTimeMillis()
        val t = (now - startTime) / 1000f
        val remainingMs = (happyUntil - now).coerceAtLeast(0L)
        val happy = remainingMs != 0L

        canvas.drawColor(0xFFE9E3F7.toInt())

        val s = minOf(width / 260f, height / 520f)
        canvas.save()
        canvas.translate(width / 2f - 10f * s, height * 0.62f)
        canvas.scale(s, s)

        val bob = sin(t * 2f) * 1.2f

        // chao e sombra
        oval(canvas, 20f, 2f, 150f, 22f, 0xFFF6DDE8.toInt())
        oval(canvas, 20f, 4f, 70f, 9f, 0x33000000)

        // patas do lado de longe
        leg(canvas, -34f, bob, cDark)
        leg(canvas, 40f, bob, cDark)

        // rabinho
        canvas.save()
        canvas.translate(-56f, -66f + bob)
        val wag = if (happy) sin(t * 20f) * 0.5f else sin(t * 3.5f) * 0.15f
        canvas.rotate((0.5f + wag) * 57.29578f)
        oval(canvas, -30f, 0f, 36f, 12f, cGray)
        oval(canvas, -58f, 0f, 12f, 10f, cWhite)
        canvas.restore()

        // corpo
        oval(canvas, 0f, -62f + bob, 62f, 36f, cGray)
        oval(canvas, -8f, -82f + bob, 50f, 14f, cSaddle)
        oval(canvas, 4f, -44f + bob, 48f, 15f, cBelly)
        oval(canvas, 50f, -62f + bob, 20f, 24f, cWhite)

        // patas do lado de perto
        leg(canvas, -20f, bob, cMid)
        leg(canvas, 54f, bob, cMid)

        // cabeca
        canvas.save()
        canvas.translate(48f, -82f + bob)
        val tilt = if (happy) sin(t * 10f) * 0.06f else sin(t * 0.8f) * 0.04f
        canvas.rotate(-tilt * 57.29578f)

        val cycle = t % 4f
        val earOn = cycle.coerceAtMost(0.4f) != 0.4f
        val ear = if (earOn) sin(cycle * 25f) * 3f else 0f
        triangle(canvas, cDark, -6f, -40f, -8f, -80f + ear, 16f, -52f)
        oval(canvas, 16f, -20f, 36f, 32f, cGray)
        oval(canvas, 24f, -6f, 30f, 20f, cWhite)
        triangle(canvas, cMid, 22f, -50f, 44f, -82f + ear, 44f, -40f)
        triangle(canvas, 0xFFD9C3C9.toInt(), 27f, -50f, 41f, -72f + ear, 41f, -46f)
        oval(canvas, 46f, -8f, 24f, 16f, 0xFFF8FAFC.toInt())
        oval(canvas, 67f, -14f, 6.5f, 5f, cNose)

        // boca
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = 2.2f
        paint.color = 0xFF4A5560.toInt()
        path.reset()
        path.moveTo(46f, -1f)
        path.quadTo(56f, 7f, 66f, -2f)
        canvas.drawPath(path, paint)
        if (happy) oval(canvas, 56f, 6f, 6f, 7f, 0xFFF28AA3.toInt())

        // olhos
        val blinkTime = (t % 3.6f).coerceAtMost(0.14f)
        val blink = blinkTime != 0.14f
        val look = sin(t * 0.6f) * 2f
        eye(canvas, 32f, -26f, blink || happy, look)
        eye(canvas, 9f, -26f, blink || happy, look)
        canvas.restore()

        // coracoes
        if (happy) {
            val remaining = remainingMs / 1000f
            val p = 1.8f - remaining
            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 26f
            paint.color = 0xFFFF9FB8.toInt()
            paint.alpha = (remaining / 1.8f * 255f).toInt().coerceIn(0, 255)
            for (i in 0..2) {
                canvas.drawText("♥", 60f + i * 24f, -150f - p * 50f - i * 12f, paint)
            }
            paint.alpha = 255
        }

        canvas.restore()

        // texto de ajuda
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = width / 22f
        paint.color = 0xFF5B4B8A.toInt()
        canvas.drawText("Toque no Lumi para fazer carinho", width / 2f, height * 0.9f, paint)

        postInvalidateOnAnimation()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            happyUntil = System.currentTimeMillis() + 1800L
            return true
        }
        return super.onTouchEvent(event)
    }
}
