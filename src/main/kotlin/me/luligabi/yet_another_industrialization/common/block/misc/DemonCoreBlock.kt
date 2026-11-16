package me.luligabi.yet_another_industrialization.common.block.misc

import me.luligabi.yet_another_industrialization.common.item.misc.DemonCoreItem
import me.luligabi.yet_another_industrialization.common.misc.YAIDamageTypes
import me.luligabi.yet_another_industrialization.common.misc.YAISounds
import me.luligabi.yet_another_industrialization.common.misc.YAITags
import me.luligabi.yet_another_industrialization.common.misc.network.ScreenFlashPacket
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SimpleWaterloggedBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.shapes.CollisionContext

class DemonCoreBlock(properties: Properties) : Block(properties), SimpleWaterloggedBlock {

    companion object {
        const val ID = "demon_core"
        const val NAME = "Demon Core"

        val CODEC = simpleCodec(::DemonCoreBlock)
        private val DAMAGE = IntegerProperty.create("damage", 0, DemonCoreItem.MAX_DAMAGE)
        private val SHAPE = box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0)
    }

    init {
        this.registerDefaultState(
            (this.stateDefinition.any() as BlockState)
                .setValue(DAMAGE, 0)
                .setValue(BlockStateProperties.WATERLOGGED, false)
        )
    }

    override fun codec() = CODEC

    override fun createBlockStateDefinition(definition: StateDefinition.Builder<Block, BlockState>) {
        definition.add(*arrayOf<Property<*>>(BlockStateProperties.WATERLOGGED, DAMAGE))
    }

    override fun updateShape(state: BlockState,
                             direction: Direction,
                             neighborState: BlockState,
                             level: LevelAccessor,
                             pos: BlockPos,
                             neighborPos: BlockPos): BlockState {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level))
        }

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos)
    }

    override fun getFluidState(state: BlockState): FluidState {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) return Fluids.WATER.getSource(false)
        return super.getFluidState(state)
    }

    override fun getStateForPlacement(ctx: BlockPlaceContext): BlockState {
        val fluidState = ctx.level.getFluidState(ctx.clickedPos)
        return this.defaultBlockState()
            .setValue(BlockStateProperties.WATERLOGGED, fluidState.`is`(Fluids.WATER))
            .setValue(DAMAGE, ctx.itemInHand.damageValue.coerceIn(0, DemonCoreItem.MAX_DAMAGE))
    }

    override fun getDrops(state: BlockState, params: LootParams.Builder): MutableList<ItemStack> {
        val drops = super.getDrops(state, params)
        drops.forEach { if (it.`is`(this.asItem())) it.damageValue = state.getValue(DAMAGE) }
        return drops
    }

    override fun getCloneItemStack(state: BlockState, target: HitResult, level: LevelReader, pos: BlockPos, player: Player): ItemStack {
        val stack = super.getCloneItemStack(state, target, level, pos, player)
        stack.damageValue = state.getValue(DAMAGE)
        return stack
    }

    override fun useItemOn(stack: ItemStack,
                           state: BlockState,
                           level: Level,
                           pos: BlockPos,
                           player: Player,
                           hand: InteractionHand,
                           hit: BlockHitResult): ItemInteractionResult {
        if (!stack.`is`(YAITags.DEMON_CORE_FIDDLERS)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION

        if (!level.isClientSide) {
            if (player is ServerPlayer) ScreenFlashPacket(4000, 0x00E1FF).sendToClient(player)
            level.playSound(null, pos, YAISounds.DEMON_CORE_SIZZLE.get(), SoundSource.BLOCKS, 1f, 1f)
            player.hurt(YAIDamageTypes.demonCore(level), Float.MAX_VALUE)
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide)
    }

    override fun getShape(state: BlockState,
                          level: BlockGetter,
                          pos: BlockPos,
                          ctx: CollisionContext) = SHAPE

    override fun isPathfindable(state: BlockState,
                                pathComputationType: PathComputationType) = false

}