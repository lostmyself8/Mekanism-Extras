package com.jerry.mekextras.common.block.attribute;

import com.jerry.mekextras.api.tier.AdvancedTier;

import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.registration.impl.BlockRegistryObject;

import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public class ExtraAttributeUpgradeable implements ExtraAttribute {

    private final Supplier<BlockRegistryObject<?, ?>> upgradeBlock;

    public ExtraAttributeUpgradeable(Supplier<BlockRegistryObject<?, ?>> upgradeBlock) {
        this.upgradeBlock = upgradeBlock;
    }

    public BlockState upgradeResult(BlockState current, AdvancedTier tier) {
        return BlockStateHelper.copyStateData(current, upgradeBlock.get());
    }
}
