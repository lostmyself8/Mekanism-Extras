package com.jerry.mekanism_extras.mixin;

import com.jerry.mekanism_extras.common.block.attribute.ExtraAttributeUpgradeable;
import com.jerry.mekanism_extras.common.registries.ExtraBlocks;

import mekanism.api.tier.BaseTier;
import mekanism.api.tier.ITier;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registries.MekanismBlockTypes;
import mekanism.common.tier.BinTier;
import mekanism.common.tier.ChemicalTankTier;
import mekanism.common.tier.EnergyCubeTier;
import mekanism.common.tier.FluidTankTier;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@Mixin(value = MekanismBlockTypes.class, remap = false)
public class MixinMekanismBlockTypes {

    @ModifyReturnValue(method = "createBin", at = @At("RETURN"))
    private static Machine<?> injectBinUltimateToAbsolute(Machine<?> original, BinTier tier, Supplier<?> tile, Supplier<?> upgradeBlock) {
        mekanism_extras$addUltimateToAbsolute(tier, original, () -> ExtraBlocks.ABSOLUTE_BIN);
        return original;
    }

    @ModifyReturnValue(method = "createEnergyCube", at = @At("RETURN"))
    private static Machine<?> injectEnergyCubeUltimateToAbsolute(Machine<?> original, EnergyCubeTier tier, Supplier<?> tile, Supplier<?> upgradeBlock) {
        mekanism_extras$addUltimateToAbsolute(tier, original, () -> ExtraBlocks.ABSOLUTE_ENERGY_CUBE);
        return original;
    }

    @ModifyReturnValue(method = "createFluidTank", at = @At("RETURN"))
    private static Machine<?> injectFluidTankUltimateToAbsolute(Machine<?> original, FluidTankTier tier, Supplier<?> tile, Supplier<?> upgradeBlock) {
        mekanism_extras$addUltimateToAbsolute(tier, original, () -> ExtraBlocks.ABSOLUTE_FLUID_TANK);
        return original;
    }

    @ModifyReturnValue(method = "createChemicalTank", at = @At("RETURN"))
    private static Machine<?> injectChemicalTankUltimateToAbsolute(Machine<?> original, ChemicalTankTier tier, Supplier<?> tile, Supplier<?> upgradeBlock) {
        mekanism_extras$addUltimateToAbsolute(tier, original, () -> ExtraBlocks.ABSOLUTE_CHEMICAL_TANK);
        return original;
    }

    @Unique
    private static void mekanism_extras$addUltimateToAbsolute(ITier tier, BlockType blockType, Supplier<BlockRegistryObject<?, ?>> upgradeBlock) {
        if (tier.getBaseTier() == BaseTier.ULTIMATE) {
            blockType.add(new ExtraAttributeUpgradeable(upgradeBlock));
        }
    }
}
