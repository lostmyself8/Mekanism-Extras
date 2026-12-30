package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.content.network.transmitter.ExtraUniversalCable;

import mekanism.common.content.network.transmitter.UniversalCable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = UniversalCable.class, remap = false)
public abstract class MixinUniversalCable {

    // A larger network must not raise the amount a single Extras cable can pull from a neighbor.
    @ModifyReturnValue(method = "getAvailablePull()I", at = @At("RETURN"))
    private int mekextras$limitPullToCableCapacity(int available) {
        return (Object) this instanceof ExtraUniversalCable cable ? (int) Math.min(available, cable.getCapacity()) : available;
    }
}
