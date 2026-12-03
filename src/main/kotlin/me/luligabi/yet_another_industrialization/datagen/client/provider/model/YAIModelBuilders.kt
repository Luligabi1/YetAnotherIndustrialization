package me.luligabi.yet_another_industrialization.datagen.client.provider.model

import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.client.model.generators.BlockStateProvider
import net.swedz.tesseract.neoforge.registry.holder.BlockHolder
import java.util.function.Consumer

object YAIModelBuilders {

    fun heavyCore(block: BlockHolder<*>): Consumer<BlockStateProvider> {
        return Consumer { provider ->
            val id = block.identifier().id()
            val texture = provider.modLoc("block/$id")
            val model = provider.models().withExistingParent(id, ResourceLocation.withDefaultNamespace("block/heavy_core"))
                .texture("all", texture)
                .texture("particle", texture)
            provider.simpleBlock(block.get(), model)
        }
    }

}
