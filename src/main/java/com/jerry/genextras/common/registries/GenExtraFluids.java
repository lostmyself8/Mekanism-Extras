package com.jerry.genextras.common.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.ExtrasChemicalConstants;

import mekanism.common.Mekanism;
import mekanism.common.fluid.MekanismFluid;
import mekanism.common.registration.impl.FluidDeferredRegister;
import mekanism.common.registration.impl.FluidRegistryObject;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.LiquidBlock;

public class GenExtraFluids {

    private GenExtraFluids() {}

    public static final FluidDeferredRegister GEN_EXTRA_FLUIDS = new FluidDeferredRegister(MekanismExtras.MOD_ID);

    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> POLONIUM_CONTAINING_SOLUTION = GEN_EXTRA_FLUIDS.register("polonium_containing_solution", 0xFF47C3A2)
            .textured(Mekanism.rl("mek_liquid/liquid"), Mekanism.rl("mek_liquid/steam_flow"));
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> POLONIUM208 = GEN_EXTRA_FLUIDS.registerLiquidChemical(ExtrasChemicalConstants.POLONIUM208);
}
