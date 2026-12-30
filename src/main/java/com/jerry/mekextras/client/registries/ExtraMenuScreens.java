package com.jerry.mekextras.client.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.client.gui.GuiExtraChemicalTank;
import com.jerry.mekextras.client.gui.GuiExtraEnergyCube;
import com.jerry.mekextras.client.gui.GuiExtraFluidTank;
import com.jerry.mekextras.client.gui.GuiReinforcedInductionMatrix;
import com.jerry.mekextras.client.gui.GuiReinforcedMatrixStats;
import com.jerry.mekextras.client.gui.machine.GuiAdvanceElectricPump;
import com.jerry.mekextras.client.gui.machine.GuiExtraFactory;
import com.jerry.mekextras.common.registries.ExtraContainerTypes;
import com.jerry.mekextras.common.tile.TileEntityExtraChemicalTank;
import com.jerry.mekextras.common.tile.TileEntityExtraEnergyCube;
import com.jerry.mekextras.common.tile.TileEntityExtraFluidTank;
import com.jerry.mekextras.common.tile.factory.TileEntityExtraFactory;
import com.jerry.mekextras.common.tile.machine.TileEntityAdvancedElectricPump;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionCasing;

import mekanism.client.registration.MenuScreenDeferredRegister;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.MekanismDeferredHolder;

import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;

public class ExtraMenuScreens {

    private ExtraMenuScreens() {}

    public static final MenuScreenDeferredRegister SCREENS = new MenuScreenDeferredRegister(MekanismExtras.MOD_ID);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityAdvancedElectricPump>, GuiAdvanceElectricPump>> ADVANCE_ELECTRIC_PUMP = SCREENS.register(ExtraContainerTypes.ADVANCE_ELECTRIC_PUMP, GuiAdvanceElectricPump::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityExtraEnergyCube>, GuiExtraEnergyCube>> EXTRA_ENERGY_CUBE = SCREENS.register(ExtraContainerTypes.EXTRA_ENERGY_CUBE, GuiExtraEnergyCube::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityExtraFluidTank>, GuiExtraFluidTank>> EXTRA_FLUID_TANK = SCREENS.register(ExtraContainerTypes.EXTRA_FLUID_TANK, GuiExtraFluidTank::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityExtraChemicalTank>, GuiExtraChemicalTank>> EXTRA_CHEMICAL_TANK = SCREENS.register(ExtraContainerTypes.EXTRA_CHEMICAL_TANK, GuiExtraChemicalTank::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityExtraFactory<?>>, GuiExtraFactory>> FACTORY = SCREENS.register(ExtraContainerTypes.FACTORY, GuiExtraFactory::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityReinforcedInductionCasing>, GuiReinforcedInductionMatrix>> REINFORCED_INDUCTION_MATRIX = SCREENS.register(ExtraContainerTypes.REINFORCED_INDUCTION_MATRIX, GuiReinforcedInductionMatrix::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityReinforcedInductionCasing>, GuiReinforcedMatrixStats>> REINFORCED_MATRIX_STATS = SCREENS.register(ExtraContainerTypes.REINFORCED_MATRIX_STATS, GuiReinforcedMatrixStats::new);

    // The Advanced Factory and More Machine screens depend on a 26.4.1 release of More Machine.
    // if (MekanismExtras.hooks.mekmm.isLoaded()) {
    // SCREENS.register(ExtraAdvancedFactoryContainerTypes.ADVANCED_FACTORY, GuiExtraAdvancedFactory::new);
    // SCREENS.register(ExtraMoreMachineContainerTypes.MORE_MACHINE_FACTORY, GuiExtraMoreMachineFactory::new);
    // }
}
