package com.jerry.mekextras.mixin.client;

import com.jerry.mekextras.common.content.network.transmitter.ExtraLogisticalTransporter;
import com.jerry.mekextras.common.tier.transmitter.ExtraTransporterTier;

import mekanism.client.render.transmitter.RenderLogisticalTransporter;
import mekanism.common.tile.transmitter.TileEntityLogisticalTransporterBase;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RenderLogisticalTransporter.class, remap = false)
public abstract class MixinRenderLogisticalTransporter {

    // Interpolate with the same speed that moves the stack on each server and client tick.
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lmekanism/common/tier/TransporterTier;getSpeed()I"))
    private int mekextras$renderSpeed(int speed, @Local(argsOnly = true) TileEntityLogisticalTransporterBase tile) {
        return tile.getTransmitter() instanceof ExtraLogisticalTransporter transporter ? ExtraTransporterTier.from(transporter.tier).getSpeed() : speed;
    }
}
