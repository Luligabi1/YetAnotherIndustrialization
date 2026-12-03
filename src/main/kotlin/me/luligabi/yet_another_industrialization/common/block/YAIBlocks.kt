package me.luligabi.yet_another_industrialization.common.block

import aztech.modern_industrialization.util.TagHelper
import com.google.common.collect.Sets
import me.luligabi.yet_another_industrialization.common.YAI
import me.luligabi.yet_another_industrialization.common.block.misc.DemonCoreBlock
import me.luligabi.yet_another_industrialization.common.item.YAIItems
import me.luligabi.yet_another_industrialization.common.item.misc.DemonCoreItem
import me.luligabi.yet_another_industrialization.common.misc.YAICreativeTab
import me.luligabi.yet_another_industrialization.datagen.client.provider.model.YAIModelBuilders
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
import net.swedz.tesseract.neoforge.registry.SortOrder
import net.swedz.tesseract.neoforge.registry.common.CommonLootTableBuilders
import net.swedz.tesseract.neoforge.registry.common.CommonModelBuilders
import net.swedz.tesseract.neoforge.registry.holder.BlockHolder
import net.swedz.tesseract.neoforge.registry.holder.BlockWithItemHolder

object YAIBlocks {

    object Registry {
        val BLOCKS: DeferredRegister.Blocks = DeferredRegister.createBlocks(YAI.ID)
        val BLOCK_ENTITIES: DeferredRegister<BlockEntityType<*>> = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, YAI.ID)

        internal val HOLDERS: MutableSet<BlockHolder<*>> = Sets.newHashSet()

        internal fun init(bus: IEventBus) {
            BLOCKS.register(bus)
            BLOCK_ENTITIES.register(bus)
        }

        fun include(holder: BlockHolder<*>) {
            HOLDERS.add(holder)
        }

    }

    fun init(bus: IEventBus) {
        Registry.init(bus)
    }

    fun values(): Set<BlockHolder<*>> = java.util.Set.copyOf(Registry.HOLDERS)


    const val SPESB_ID = "steel_plated_end_stone_bricks"
    val STEEL_PLATED_END_STONE_BRICKS = create(
        SPESB_ID, "Steel Plated End Stone Bricks",
        ::Block, ::BlockItem,
        YAICreativeTab.Order.PARTS
    )
        .withModel(CommonModelBuilders::blockCubeAll)
        .withLootTable(CommonLootTableBuilders::self)
        .withProperties({ it.mapColor(MapColor.METAL).destroyTime(2f).explosionResistance(6f).requiresCorrectToolForDrops() })
        .register()

    val DEMON_CORE = create(
        DemonCoreBlock.ID, DemonCoreBlock.NAME,
        ::DemonCoreBlock,
        ::DemonCoreItem,
        YAICreativeTab.Order.MINOR_ITEMS
    )
        .item({ it.withModelBuilder(CommonModelBuilders::generated) })
        .withModel(YAIModelBuilders::heavyCore)
        .withLootTable(CommonLootTableBuilders::self)
        .withProperties({ it.mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundType.METAL).strength(2f, 6f).requiresCorrectToolForDrops() })
        .register()

    val SINGULARITY_BLOCK = create(
        "singularity_block", "Block of Singularity",
        ::Block, ::BlockItem,
        YAICreativeTab.Order.PARTS
    )
        .withModel(CommonModelBuilders::blockCubeAll)
        .withLootTable(CommonLootTableBuilders::self)
        .register()

    private fun <B: Block, I: BlockItem> create(id: String,
                                        englishName: String,
                                        blockCreator: (BlockBehaviour.Properties) -> B,
                                        itemCreator: (Block, Item.Properties) -> I,
                                        sortOrder: SortOrder): BlockWithItemHolder<B, I> {

        val holder = BlockWithItemHolder(
            YAI.id(id), englishName,
            Registry.BLOCKS, blockCreator,
            YAIItems.Registry.ITEMS, itemCreator
        )

        holder.item().sorted(sortOrder)
        holder.tag(TagHelper.getMiningLevelTag(1))

        Registry.include(holder)
        YAIItems.Registry.include(holder.item())
        return holder
    }

}