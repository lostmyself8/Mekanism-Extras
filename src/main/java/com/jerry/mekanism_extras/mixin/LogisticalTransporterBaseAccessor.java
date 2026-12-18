package com.jerry.mekanism_extras.mixin;

import mekanism.common.content.network.transmitter.LogisticalTransporterBase;
import mekanism.common.content.transporter.TransporterStack;

import net.minecraft.core.BlockPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(value = LogisticalTransporterBase.class, remap = false)
public interface LogisticalTransporterBaseAccessor {

    @Invoker("entityEntering")
    void mekanismExtras$entityEntering(TransporterStack stack, int progress);

    @Invoker("recalculate")
    boolean mekanismExtras$recalculate(int stackId, TransporterStack stack, @Nullable BlockPos from);
}
