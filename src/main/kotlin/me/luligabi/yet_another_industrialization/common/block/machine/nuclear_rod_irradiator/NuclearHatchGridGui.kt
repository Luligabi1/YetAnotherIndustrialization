package me.luligabi.yet_another_industrialization.common.block.machine.nuclear_rod_irradiator

import aztech.modern_industrialization.machines.gui.GuiComponentServer
import aztech.modern_industrialization.thirdparty.fabrictransfer.api.item.ItemVariant
import me.luligabi.yet_another_industrialization.common.YAI
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.Unit

class NuclearHatchGridGui(
    private val dataSupplier: () -> Data
) : GuiComponentServer<Unit, NuclearHatchGridGui.Data> {

    override fun getParams() = Unit.INSTANCE

    override fun extractData() = dataSupplier()

    override fun getType() = TYPE

    companion object {
        val TYPE = GuiComponentServer.Type(
            YAI.id("nuclear_hatch_grid_gui"),
            StreamCodec.unit(Unit.INSTANCE),
            Data.STREAM_CODEC
        )
    }

    data class Cell(val present: Boolean,
                    val variant: ItemVariant,
                    val amount: Long,
                    val itemHatch: Boolean) {
        companion object {
            val STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Cell::present,
                ItemVariant.STREAM_CODEC, Cell::variant,
                ByteBufCodecs.VAR_LONG, Cell::amount,
                ByteBufCodecs.BOOL, Cell::itemHatch,
                ::Cell
            )
        }
    }

    data class Data(val valid: Boolean,
                    val sizeX: Int,
                    val sizeY: Int,
                    val cells: List<Cell>) {
        companion object {
            val EMPTY = Data(false, 0, 0, listOf())

            val STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Data::valid,
                ByteBufCodecs.VAR_INT, Data::sizeX,
                ByteBufCodecs.VAR_INT, Data::sizeY,
                Cell.STREAM_CODEC.apply(ByteBufCodecs.list()), Data::cells,
                ::Data
            )
        }
    }

}
