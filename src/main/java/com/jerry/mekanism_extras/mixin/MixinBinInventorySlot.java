package com.jerry.mekanism_extras.mixin;

import com.jerry.mekanism_extras.common.item.block.ExtraItemBlockBin;

import mekanism.common.inventory.slot.BinInventorySlot;

import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(value = BinInventorySlot.class, remap = false)
public abstract class MixinBinInventorySlot {

    @ModifyExpressionValue(method = "<init>(Lmekanism/api/IContentsListener;Lmekanism/common/tier/BinTier;)V",
                           at = @At(value = "FIELD", target = "Lmekanism/common/inventory/slot/BinInventorySlot;validator:Ljava/util/function/Predicate;", opcode = Opcodes.GETSTATIC))
    private static Predicate<ItemStack> mekanismExtras$excludeExtraBins(Predicate<ItemStack> original) {
        return original.and(stack -> !(stack.getItem() instanceof ExtraItemBlockBin));
    }
}
