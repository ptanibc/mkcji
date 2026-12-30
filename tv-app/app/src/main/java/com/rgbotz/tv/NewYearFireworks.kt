package com.rgbotz.tv

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

/**
 * v2.84 — NEW YEAR fireworks OVERLAY — sirf HOME screen (MainActivity) par, 2 Jan 2027 IST tak.
 *
 * - Date-gate: Asia/Kolkata me 3 Jan 2027 00:00 (yaani 2 Jan ka END) ke baad onDraw khud kuch
 *   nahi render karta — view waise hi pada rahta hai, agle build me hata dena.
 * - TV-SAFE: focusable/clickable NAHI — D-pad navigation par zero asar (tiles waise hi chalte hain).
 * - HALKA: ek waqt me max 2 rockets, ~240 particles ka cap, sirf postInvalidateOnAnimation loop;
 *   activity pause = draws rukte hain (loop khud thanda), resume par onVisibilityChanged kick deta hai.
 */
class NewYearFireworks(context: Context) : View(context) {

    private class P(var x: Float, var y: Float, var vx: Float, var vy: Float,
                    var life: Float, var col: Int, var r: Float)

    private class Rocket(var x: Float, var y: Float, var vy: Float, var targetY: Float, var col: Int)

    private val rnd = java.util.Random()
    private val parts = ArrayList<P>(256)
    private val rockets = ArrayList<Rocket>(4)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private var lastNanos = 0L
    private var nextLaunch = 0L
    private val palette = intArrayOf(
        0xFFFFD54A.toInt(), 0xFFFFB74D.toInt(), 0xFFEF5350.toInt(), 0xFFAB47BC.toInt(),
        0xFF4FA3E3.toInt(), 0xFF66BB6A.toInt(), 0xFFFFD180.toInt())

    init {
        isFocusable = false
        isClickable = false
        isLongClickable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }


    private fun dp(v: Float) = v * resources.displayMetrics.density

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        lastNanos = 0
        if (visibility == VISIBLE) postInvalidateOnAnimation()
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        if (!shouldShow()) { rockets.clear(); parts.clear(); return }   // window nikal gaya
        val now = System.nanoTime()
        val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastNanos = now
        val w = width.toFloat(); val h = height.toFloat()
        if (w < 10f || h < 10f) return

        // naya rocket (max 2 ek saath, ~1.1–2.5s gap)
        if (now >= nextLaunch && rockets.size < 2) {
            rockets.add(Rocket(
                w * (0.15f + rnd.nextFloat() * 0.70f), h * 0.99f,
                -h * (0.55f + rnd.nextFloat() * 0.25f) / 1.4f,
                h * (0.16f + rnd.nextFloat() * 0.30f),
                palette[rnd.nextInt(palette.size)]))
            nextLaunch = now + 1_100_000_000L + rnd.nextInt(1400) * 1_000_000L
        }

        // rockets: uchhalte hain, target height par phatte hain
        val ri = rockets.iterator()
        while (ri.hasNext()) {
            val r = ri.next()
            r.y += r.vy * dt
            fill.color = 0x4DFFFFFF
            c.drawCircle(r.x, r.y, dp(4.5f), fill)
            fill.color = r.col
            c.drawCircle(r.x, r.y, dp(2.2f), fill)
            if (r.y <= r.targetY) { burst(r.x, r.y, r.col); ri.remove() }
        }

        // particles: gravity + drag + fade
        val pi = parts.iterator()
        while (pi.hasNext()) {
            val p = pi.next()
            p.life -= dt
            if (p.life <= 0f) { pi.remove(); continue }
            p.vy += dp(150f) * dt
            p.vx *= (1f - 0.65f * dt); p.vy *= (1f - 0.65f * dt)
            p.x += p.vx * dt; p.y += p.vy * dt
            val a = (p.life / 2f).coerceIn(0f, 1f)
            fill.color = ((a * 255f).toInt() shl 24) or (p.col and 0x00FFFFFF)
            c.drawCircle(p.x, p.y, p.r * (0.45f + 0.55f * a), fill)
        }

        postInvalidateOnAnimation()
    }

    /** Ek burst: radial particles + thoda sparkle mix. */
    private fun burst(x: Float, y: Float, col: Int) {
        val n = 44 + rnd.nextInt(28)
        val speed = dp(180f) + rnd.nextInt(dp(120f).toInt().coerceAtLeast(1))
        for (i in 0 until n) {
            val ang = Math.PI * 2.0 * i / n + rnd.nextDouble() * 0.14
            val sp = speed * (0.30f + rnd.nextFloat() * 0.80f)
            parts.add(P(x, y, (Math.cos(ang) * sp).toFloat(), (Math.sin(ang) * sp).toFloat(),
                1.0f + rnd.nextFloat() * 1.0f,
                if (rnd.nextBoolean()) col else palette[rnd.nextInt(palette.size)],
                dp(1.5f) + rnd.nextFloat() * dp(1.3f)))
        }
        if (parts.size > 240) parts.subList(0, parts.size - 240).clear()
    }

    companion object {
        /** Gate: 3 Jan 2027 00:00 IST (2 Jan ka end) tak true. MainActivity isse PEHLE check
         *  karta hai (overlay lagana hai ya nahi); onDraw bhi isi se khud re-check karta hai. */
        fun shouldShow(): Boolean {
            val tz = java.util.TimeZone.getTimeZone("Asia/Kolkata")
            val now = java.util.Calendar.getInstance(tz)
            val end = java.util.Calendar.getInstance(tz).apply {
                clear(); set(2027, java.util.Calendar.JANUARY, 3, 0, 0, 0)
            }
            return now.before(end)
        }
    }
}
