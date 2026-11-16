package me.luligabi.yet_another_industrialization.common.misc.network

import me.luligabi.yet_another_industrialization.client.ScreenFlash
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.swedz.tesseract.neoforge.packet.CustomPacket
import net.swedz.tesseract.neoforge.packet.PacketContext

class ScreenFlashPacket(private val durationMs: Int,
                        private val rgb: Int) : CustomPacket {

    companion object {
        val STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ScreenFlashPacket::durationMs,
            ByteBufCodecs.INT, ScreenFlashPacket::rgb,
            ::ScreenFlashPacket
        )
    }

    override fun handle(ctx: PacketContext) {
        ctx.assertClientbound()
        ScreenFlash.trigger(durationMs, rgb)
    }

    override fun type() = YAIPackets.getType(this::class.java)
}
