package me.luligabi.yet_another_industrialization.client

import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.LayeredDraw

object ScreenFlash: LayeredDraw.Layer {

    private var startTime = 0L
    private var durationMs = 0L
    private var rgb = 0

    private const val FADE_IN_MS = 60L
    private const val HOLD_FRACTION = 0.15

    fun trigger(durationMs: Int, rgb: Int) {
        this.startTime = System.currentTimeMillis()
        this.durationMs = durationMs.toLong()
        this.rgb = rgb and 0xFFFFFF
    }

    override fun render(graphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val elapsed = System.currentTimeMillis() - startTime
        if (elapsed >= durationMs) return

        val alpha = when {
            elapsed < FADE_IN_MS -> elapsed.toDouble() / FADE_IN_MS
            else -> {
                val holdEnd = FADE_IN_MS + (durationMs * HOLD_FRACTION).toLong()
                if (elapsed < holdEnd) 1.0
                else {
                    val t = (elapsed - holdEnd).toDouble() / (durationMs - holdEnd)
                    val inv = 1.0 - t
                    inv * inv * inv
                }
            }
        }
        val a = (alpha * 255).toInt().coerceIn(0, 255)
        if (a == 0) return

        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), (a shl 24) or rgb)
    }
}
