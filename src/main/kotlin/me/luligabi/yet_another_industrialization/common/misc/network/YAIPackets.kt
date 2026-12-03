package me.luligabi.yet_another_industrialization.common.misc.network

import me.luligabi.yet_another_industrialization.common.YAI
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.swedz.tesseract.neoforge.packet.CustomPacket
import net.swedz.tesseract.neoforge.packet.PacketRegistry

object YAIPackets {

    fun init(event: RegisterPayloadHandlersEvent) {
        create("supplied_shape_select", SuppliedShapeSelectPacket::class.java, SuppliedShapeSelectPacket.STREAM_CODEC)
        create("toggle_checkbox", ToggleCheckboxPacket::class.java, ToggleCheckboxPacket.STREAM_CODEC)


        create("slot_locker_change_mode", SlotLockerChangeModePacket::class.java, SlotLockerChangeModePacket.STREAM_CODEC)
        create("slot_locker_drag_packet", SlotLockerDragPacket::class.java, SlotLockerDragPacket.STREAM_CODEC)

        create("toggle_industrialists_goggles", ToggleIndustrialistsGogglesPacket::class.java, ToggleIndustrialistsGogglesPacket.STREAM_CODEC)

        create("toggle_colorizer_option", ToggleColorizerOptionPacket::class.java, ToggleColorizerOptionPacket.STREAM_CODEC)

        create("screen_flash", ScreenFlashPacket::class.java, ScreenFlashPacket.STREAM_CODEC)

        REGISTRY.registerAll(event)
    }

    fun getType(packetClass: Class<out CustomPacket>) = REGISTRY.getType(packetClass)

    private fun <P : CustomPacket> create(
        id: String,
        packetClass: Class<P>,
        packetCodec: StreamCodec<in RegistryFriendlyByteBuf, P>
    ) {
        REGISTRY.create(id, packetClass, packetCodec)
    }

    private val REGISTRY = PacketRegistry.create<CustomPacket>(YAI.ID)
}