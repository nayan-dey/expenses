package com.kharcha.app.platform

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/*
 * The streak tree as a plain picture.
 *
 * It is drawn with Android's own Canvas rather than Compose, because it is needed where
 * Compose cannot reach: home-screen widgets only accept bitmaps.
 *
 * Everything is laid out on a 100 by 100 grid and scaled to the size asked for.
 */

private const val BODY = 0xFFFFC940.toInt()

/** Ready-made pictures for widgets. */
object HabitArt {

    /**
     * The streak tree at one of its six stages (see domain/Habit.kt).
     *
     * @param thirsty today has not been logged yet: the leaves are drawn dry
     */
    fun tree(stage: Int, thirsty: Boolean, px: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val u = px / 100f
        val leaf = if (thirsty) 0xFFC2B45C.toInt() else 0xFF45C486.toInt()
        val leafDeep = if (thirsty) 0xFF9C9248.toInt() else 0xFF2E9E66.toInt()
        val trunk = 0xFFB08A63.toInt()
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            color = trunk
        }
        fun blob(x: Float, y: Float, r: Float, color: Int) {
            fill.color = color
            canvas.drawCircle(x * u, y * u, r * u, fill)
        }
        fun stem(toY: Float, width: Float) {
            line.strokeWidth = width * u
            canvas.drawLine(50f * u, 87f * u, 50f * u, toY * u, line)
        }
        // The soil.
        fill.color = 0x33FFFFFF
        canvas.drawOval(RectF(14f * u, 81f * u, 86f * u, 94f * u), fill)
        when (stage.coerceIn(0, 5)) {
            0 -> blob(50f, 84f, 4.5f, trunk)
            1 -> {
                stem(70f, 3f)
                blob(44f, 68f, 6.5f, leaf)
                blob(56.5f, 65f, 6.5f, leafDeep)
            }
            2 -> {
                stem(54f, 4.5f)
                blob(40f, 55f, 10f, leafDeep)
                blob(60f, 52f, 10f, leaf)
                blob(50f, 42f, 11f, leaf)
            }
            3 -> {
                stem(50f, 7f)
                blob(37f, 46f, 16f, leafDeep)
                blob(63f, 46f, 16f, leafDeep)
                blob(50f, 32f, 17f, leaf)
            }
            4 -> {
                stem(50f, 9f)
                blob(33f, 46f, 19f, leafDeep)
                blob(67f, 46f, 19f, leafDeep)
                blob(50f, 46f, 19f, leaf)
                blob(50f, 27f, 20f, leaf)
            }
            else -> {
                stem(50f, 11f)
                blob(29f, 45f, 21f, leafDeep)
                blob(71f, 45f, 21f, leafDeep)
                blob(38f, 27f, 17f, leaf)
                blob(62f, 27f, 17f, leaf)
                blob(50f, 42f, 22f, leaf)
                blob(50f, 20f, 16f, leaf)
                // Fruit: what a long streak earns. A thirsty tree keeps its fruit.
                listOf(30f to 48f, 44f to 30f, 60f to 44f, 70f to 36f, 52f to 54f, 38f to 40f).forEach { (x, y) -> blob(x, y, 3.4f, BODY) }
            }
        }
        return bitmap
    }
}
