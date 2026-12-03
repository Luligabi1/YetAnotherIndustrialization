package me.luligabi.yet_another_industrialization.client.component

import aztech.modern_industrialization.MIText
import aztech.modern_industrialization.client.machines.gui.ClientComponentRenderer
import aztech.modern_industrialization.client.machines.gui.GuiComponentClient
import aztech.modern_industrialization.client.machines.gui.MachineScreen
import aztech.modern_industrialization.util.TextHelper
import me.luligabi.yet_another_industrialization.common.block.machine.nuclear_rod_irradiator.NuclearHatchGridGui
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.util.Unit

class NuclearHatchGridGuiClient(params: Unit, data: NuclearHatchGridGui.Data) :
    GuiComponentClient<Unit, NuclearHatchGridGui.Data>(params, data) {

    private companion object {
        const val SLOT_SIZE = 18
        const val GUI_WIDTH = 176
        const val Y = 20
        // TODO can these be obtained from somewhere else?
        const val BORDER_DARK = 0xFF373737.toInt()
        const val BORDER_LIGHT = 0xFFFFFFFF.toInt()
        const val NUCLEAR_HATCH_FILL = 0xFF29A329.toInt()
        const val ITEM_HATCH_FILL = 0xFFFF8040.toInt()
    }

    override fun createRenderer(screen: MachineScreen) = Renderer()

    inner class Renderer : ClientComponentRenderer {

        private fun originX() = (GUI_WIDTH - data.sizeX * SLOT_SIZE) / 2

        override fun renderBackground(gui: GuiGraphics,
                                      x: Int,
                                      y: Int) {
            if (!data.valid) {
                val font = Minecraft.getInstance().font
                val text = MIText.MultiblockShapeInvalid.text().setStyle(TextHelper.RED.withBold(true))
                gui.drawString(font, text, x + GUI_WIDTH / 2 - font.width(text) / 2, y + 44, 0xFFFFFF, false)
                return
            }

            for (i in 0 until data.sizeX) {
                for (j in 0 until data.sizeY) {
                    val cell = data.cells.getOrNull(i * data.sizeY + j) ?: continue
                    if (!cell.present) continue
                    val sx = x + originX() + i * SLOT_SIZE
                    val sy = y + Y + j * SLOT_SIZE
                    gui.fill(sx, sy, sx + SLOT_SIZE, sy + SLOT_SIZE, BORDER_DARK)
                    gui.fill(sx + 1, sy + 1, sx + SLOT_SIZE, sy + SLOT_SIZE, BORDER_LIGHT)
                    gui.fill(sx + 1, sy + 1, sx + SLOT_SIZE - 1, sy + SLOT_SIZE - 1, if (cell.itemHatch) ITEM_HATCH_FILL else NUCLEAR_HATCH_FILL)

                    if (cell.variant.isBlank || cell.amount <= 0) continue
                    val stack = cell.variant.toStack(cell.amount.toInt())
                    gui.renderItem(stack, sx + 1, sy + 1)
                    gui.renderItemDecorations(Minecraft.getInstance().font, stack, sx + 1, sy + 1)
                }
            }
        }

        override fun renderTooltip(screen: MachineScreen,
                                   font: Font,
                                   guiGraphics: GuiGraphics,
                                   x: Int,
                                   y: Int,
                                   cursorX: Int,
                                   cursorY: Int): Boolean {
            if (!data.valid) return true

            val relX = cursorX - x - originX()
            val relY = cursorY - y - Y
            if (relX < 0 || relY < 0) return true
            val i = relX / SLOT_SIZE
            val j = relY / SLOT_SIZE
            if (i >= data.sizeX || j >= data.sizeY) return true

            val cell = data.cells.getOrNull(i * data.sizeY + j) ?: return true
            if (!cell.present || cell.variant.isBlank || cell.amount <= 0) return true

            val stack = cell.variant.toStack(cell.amount.toInt())
            guiGraphics.renderTooltip(font, Screen.getTooltipFromItem(Minecraft.getInstance(), stack), stack.tooltipImage, cursorX, cursorY)
            return true
        }
    }

}
