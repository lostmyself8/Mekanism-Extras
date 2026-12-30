package com.jerry.mekextras.common.block.attribute;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.IAdvancedTier;

import mekanism.common.block.attribute.Attribute;

import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;

/// Reads the Extras progression separately from the underlying Mekanism transport tier.
public interface ExtraAttribute extends Attribute {

    /// Resolves a registered block holder during tile construction.
    @Nullable
    static <TIER extends IAdvancedTier> TIER getAdvancedTier(Holder<Block> block, Class<TIER> tierClass) {
        return getAdvancedTier(block.value(), tierClass);
    }

    /// Resolves the required tier before a block entity initializes its containers.
    static <TIER extends IAdvancedTier> TIER getAdvancedTierNN(Holder<Block> block, Class<TIER> tierClass) {
        return getAdvancedTierNN(block.value(), tierClass);
    }

    /// Requires the declared Extras tier so item registration fails if the block is missing its tier.
    static <TIER extends IAdvancedTier> TIER getAdvancedTierNN(Block block, Class<TIER> tierClass) {
        return tierClass.cast(Attribute.getOrThrow(block, ExtraAttributeTier.class).tier());
    }

    /// Returns the machine-specific tier, or null when this is a base Mekanism block.
    @Nullable
    static <TIER extends IAdvancedTier> TIER getAdvancedTier(Block block, Class<TIER> tierClass) {
        ExtraAttributeTier<?> attr = Attribute.get(block, ExtraAttributeTier.class);
        return attr == null ? null : tierClass.cast(attr.tier());
    }

    /// Installers treat an unextended Mekanism machine as the predecessor to Absolute.
    @Nullable
    static AdvancedTier getAdvancedTier(Block block) {
        ExtraAttributeTier<?> attr = Attribute.get(block, ExtraAttributeTier.class);
        return attr == null ? null : attr.tier().getAdvanceTier();
    }
}
