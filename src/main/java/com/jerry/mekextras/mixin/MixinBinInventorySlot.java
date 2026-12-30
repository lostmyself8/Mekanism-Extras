package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.item.block.ItemBlockExtraBin;

import mekanism.common.inventory.slot.BinInventorySlot;

import net.neoforged.neoforge.transfer.item.ItemResource;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(value = BinInventorySlot.class, remap = false)
public abstract class MixinBinInventorySlot {

    @Final
    @Shadow
    @Mutable
    public static Predicate<ItemResource> validator;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void mekextras$excludeExtraBins(CallbackInfo ci) {
        validator = validator.and(resource -> !(resource.getItem() instanceof ItemBlockExtraBin));
    }
}
