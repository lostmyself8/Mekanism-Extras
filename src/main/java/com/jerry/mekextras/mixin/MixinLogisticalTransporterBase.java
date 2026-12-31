package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.content.network.transmitter.ExtraLogisticalTransporter;
import com.jerry.mekextras.common.tier.transmitter.ExtraTransporterTier;

import mekanism.common.content.network.transmitter.LogisticalTransporterBase;
import mekanism.common.tier.TransporterTier;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LogisticalTransporterBase.class, remap = false)
public abstract class MixinLogisticalTransporterBase {

    @Shadow
    @Final
    public TransporterTier tier;

    @Unique
    private int mekextras$transportSpeed(int speed) {
        if ((Object) this instanceof ExtraLogisticalTransporter) {
            speed = ExtraTransporterTier.from(tier).getSpeed();
            if (speed <= 0) {
                throw new IllegalStateException("Logistical transporter speeds must be positive");
            }
        }
        return speed;
    }

    @ModifyExpressionValue(method = { "onUpdateClient", "tickTransit" }, at = @At(value = "INVOKE", target = "Lmekanism/common/tier/TransporterTier;getSpeed()I"), require = 2)
    private int mekextras$progressSpeed(int speed) {
        return mekextras$transportSpeed(speed);
    }

    // Keep Mekanism's ultimate tier as the common numerator across mixed networks.
    @ModifyExpressionValue(method = "getCost", at = @At(value = "INVOKE", target = "Lmekanism/common/tier/TransporterTier;getSpeed()I", ordinal = 1))
    private int mekextras$pathCostSpeed(int speed) {
        return mekextras$transportSpeed(speed);
    }

    @ModifyExpressionValue(method = "tryPull", at = @At(value = "INVOKE", target = "Lmekanism/common/tier/TransporterTier;getPullAmount()I"))
    private int mekextras$pullAmount(int amount) {
        return (Object) this instanceof ExtraLogisticalTransporter ? ExtraTransporterTier.from(tier).getPullAmount() : amount;
    }
}
