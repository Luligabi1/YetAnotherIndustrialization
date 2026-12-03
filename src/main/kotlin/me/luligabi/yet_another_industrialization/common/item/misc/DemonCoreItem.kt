package me.luligabi.yet_another_industrialization.common.item.misc

import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block

class DemonCoreItem(block: Block, properties: Properties): BlockItem(block, properties.durability(MAX_DAMAGE)) {

    override fun isEnchantable(stack: ItemStack) = false

    override fun isBookEnchantable(stack: ItemStack, book: ItemStack) = false

    companion object {
        const val MAX_DAMAGE = 320
    }

}