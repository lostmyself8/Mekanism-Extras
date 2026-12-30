package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.resource.ore.ExtraOreType;

import mekanism.common.registries.MekanismBlocks;
import mekanism.common.resource.ore.OreType;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = MekanismBlocks.class, remap = false)
public abstract class MixinMekanismBlocks {

    // ExtraBlocks owns the two ore blocks. Resolving that registry here would create an initialization cycle.
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "FIELD", target = "Lmekanism/common/resource/ore/OreType;VALUES:Ljava/util/List;"))
    private static List<OreType> mekextras$skipExtraOres(List<OreType> ores) {
        return ores.stream().filter(ore -> ore != ExtraOreType.NAQUADAH).toList();
    }
}
