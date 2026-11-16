package me.luligabi.yet_another_industrialization.datagen.server.provider.tag

import me.luligabi.yet_another_industrialization.common.YAI
import me.luligabi.yet_another_industrialization.common.misc.YAIDamageTypes
import net.minecraft.core.HolderLookup
import net.minecraft.data.tags.DamageTypeTagsProvider
import net.minecraft.tags.DamageTypeTags
import net.neoforged.neoforge.data.event.GatherDataEvent
import java.util.concurrent.CompletableFuture

class DamageTypeTagProvider(
    event: GatherDataEvent,
    lookupProvider: CompletableFuture<HolderLookup.Provider>
): DamageTypeTagsProvider(event.generator.packOutput, lookupProvider, YAI.ID, event.existingFileHelper) {

    override fun addTags(lookupProvider: HolderLookup.Provider) {
        this.tag(DamageTypeTags.BYPASSES_INVULNERABILITY)
            .add(YAIDamageTypes.DEMON_CORE)
        this.tag(DamageTypeTags.BYPASSES_ARMOR)
            .add(YAIDamageTypes.DEMON_CORE)
        this.tag(DamageTypeTags.BYPASSES_EFFECTS)
            .add(YAIDamageTypes.DEMON_CORE)
        this.tag(DamageTypeTags.BYPASSES_ENCHANTMENTS)
            .add(YAIDamageTypes.DEMON_CORE)
        this.tag(DamageTypeTags.BYPASSES_RESISTANCE)
            .add(YAIDamageTypes.DEMON_CORE)
        this.tag(DamageTypeTags.BYPASSES_COOLDOWN)
            .add(YAIDamageTypes.DEMON_CORE)
    }

}
