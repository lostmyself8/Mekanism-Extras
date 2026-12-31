package com.jerry.mekextras.common.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.ExtrasChemicalConstants;

import mekanism.common.fluid.MekanismFluid;
import mekanism.common.registration.impl.FluidDeferredRegister;
import mekanism.common.registration.impl.FluidRegistryObject;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.bus.api.IEventBus;

public class ExtraFluids {

    private ExtraFluids() {}

    public static final FluidDeferredRegister EXTRA_FLUIDS = new FluidDeferredRegister(MekanismExtras.MOD_ID);

    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> NAQUADAH_HEXAFLUORIDE = EXTRA_FLUIDS.registerLiquidChemical(ExtrasChemicalConstants.NAQUADAH_HEXAFLUORIDE);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> FLUORINATED_NAQUADAH_URANIUM_FUEL = EXTRA_FLUIDS.registerLiquidChemical(ExtrasChemicalConstants.FLUORINATED_NAQUADAH_URANIUM_FUEL);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> RICH_NAQUADAH_FUEL = EXTRA_FLUIDS.registerLiquidChemical(ExtrasChemicalConstants.RICH_NAQUADAH_FUEL);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> RICH_URANIUM_FUEL = EXTRA_FLUIDS.registerLiquidChemical(ExtrasChemicalConstants.RICH_URANIUM_FUEL);

    public static void register(IEventBus eventBus) {
        EXTRA_FLUIDS.register(eventBus);
    }
}
