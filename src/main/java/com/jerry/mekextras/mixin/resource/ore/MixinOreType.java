package com.jerry.mekextras.mixin.resource.ore;

import com.jerry.mekextras.common.resource.ExtrasResource;
import com.jerry.mekextras.common.resource.ore.ExtraOreType;

import mekanism.common.resource.IResource;
import mekanism.common.resource.ore.BaseOreConfig;
import mekanism.common.resource.ore.OreAnchor;
import mekanism.common.resource.ore.OreType;
import mekanism.common.world.height.HeightShape;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Arrays;

@Mixin(value = OreType.class, remap = false)
public abstract class MixinOreType {

    @Invoker("<init>")
    private static OreType mekextras$create(String name, int ordinal, IResource resource, float smeltingXp, BaseOreConfig... configs) {
        throw new AssertionError();
    }

    // Insert the new value before Mekanism derives both VALUES and CODEC from the enum array.
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lmekanism/common/resource/ore/OreType;$values()[Lmekanism/common/resource/ore/OreType;"))
    private static OreType[] mekextras$appendNaquadah(OreType[] ores) {
        OreType[] expanded = Arrays.copyOf(ores, ores.length + 1);
        ExtraOreType.NAQUADAH = mekextras$create("NAQUADAH", ores.length, ExtrasResource.NAQUADAH, 0.6F,
                new BaseOreConfig("small", 8, 0, 4, HeightShape.TRAPEZOID, OreAnchor.absolute(-62), OreAnchor.absolute(-59)),
                new BaseOreConfig("middle", 24, 0, 6, HeightShape.TRAPEZOID, OreAnchor.absolute(10), OreAnchor.absolute(30)));
        expanded[ores.length] = ExtraOreType.NAQUADAH;
        return expanded;
    }
}
