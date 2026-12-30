package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.item.block.machine.ItemBlockExtraFluidTank;

import mekanism.common.item.block.ItemBlockFluidTank.FluidTankCauldronInteraction;
import mekanism.common.item.block.ItemBlockFluidTank.FluidTankItemDispenseBehavior;
import mekanism.common.registries.MekanismBlocks;

import net.minecraft.world.item.Item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = { FluidTankItemDispenseBehavior.class, FluidTankCauldronInteraction.class }, remap = false)
public abstract class MixinFluidTankInteractions {

    // Ordinal zero supplies both INSTANCEOF and CHECKCAST before getMode reads BUCKET_MODE from the original stack.
    // Only substitute the reader. The cauldron's second getItem call still records the actual item for statistics.
    @SuppressWarnings("UnresolvedMixinReference")
    @ModifyExpressionValue(method = {
            "execute(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/dispenser/DispenseBehavior$DispenseResult;",
            "interact(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult;"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;", ordinal = 0), allow = 1)
    private Item mekextras$bucketModeReader(Item item) {
        return item instanceof ItemBlockExtraFluidTank ? MekanismBlocks.BASIC_FLUID_TANK.asItem() : item;
    }
}
