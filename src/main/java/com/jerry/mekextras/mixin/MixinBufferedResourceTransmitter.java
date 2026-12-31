package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.content.network.transmitter.ExtraMechanicalPipe;
import com.jerry.mekextras.common.content.network.transmitter.ExtraPressurizedTube;
import com.jerry.mekextras.common.tier.transmitter.ExtraPipeTier;
import com.jerry.mekextras.common.tier.transmitter.ExtraTubeTier;

import mekanism.common.content.network.transmitter.BufferedResourceTransmitter;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BufferedResourceTransmitter.class, remap = false)
public abstract class MixinBufferedResourceTransmitter {

    @ModifyExpressionValue(method = "getAvailablePull", at = @At(value = "INVOKE", target = "Lmekanism/common/tier/IStorageTier;getTransferRate()I"))
    private int mekextras$transferRate(int rate) {
        if ((Object) this instanceof ExtraMechanicalPipe pipe) {
            return ExtraPipeTier.from(pipe.getTier()).getTransferRate();
        } else if ((Object) this instanceof ExtraPressurizedTube tube) {
            return ExtraTubeTier.from(tube.getTier()).getTransferRate();
        }
        return rate;
    }
}
