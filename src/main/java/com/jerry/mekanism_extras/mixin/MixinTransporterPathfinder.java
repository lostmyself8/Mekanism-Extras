package com.jerry.mekanism_extras.mixin;

import mekanism.common.content.network.InventoryNetwork;
import mekanism.common.content.transporter.TransporterPathfinder.Pathfinder;
import mekanism.common.util.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps path estimates admissible when Extras transporters cost less than one per block.
 */
@Mixin(value = Pathfinder.class, remap = false)
public abstract class MixinTransporterPathfinder {

    @Shadow
    @Final
    private InventoryNetwork network;

    @Unique
    private boolean mekanismExtras$hasSubUnitCost;

    @Inject(method = "find", at = @At("HEAD"))
    private void mekanismExtras$checkCosts(Long2ObjectMap<ChunkAccess> chunkMap, CallbackInfoReturnable<Boolean> cir) {
        mekanismExtras$hasSubUnitCost = network.getTransmitters().stream().anyMatch(transmitter -> transmitter.getCost() < 1);
    }

    // Ordinal two is the estimate for a neighbor. The first two distances bound the search area.
    @Redirect(method = "find", at = @At(value = "INVOKE", target = "Lmekanism/common/util/WorldUtils;distanceBetween(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)D", ordinal = 2))
    private double mekanismExtras$estimateRemainingCost(BlockPos start, BlockPos end) {
        return mekanismExtras$hasSubUnitCost ? 0 : WorldUtils.distanceBetween(start, end);
    }
}
